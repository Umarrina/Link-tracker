package backend.academy.linktracker.scrapper.scheduler;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import backend.academy.linktracker.scrapper.ScrapperApplication;
import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest(classes = ScrapperApplication.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Testcontainers
@TestPropertySource(properties = "app.notification.mode=kafka")
class KafkaEndToEndIntegrationTest {

    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>(
                    DockerImageName.parse("postgres:17"))
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    private static final KafkaContainer KAFKA =
            new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.4.0"));

    static {
        POSTGRES.start();
        KAFKA.start();
    }

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(WireMockConfiguration.wireMockConfig().dynamicPort())
            .build();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
        registry.add("app.github.base-url", () -> "http://localhost:" + wireMock.getPort());
        registry.add("app.kafka.topic.notifications", () -> "link-updates");
    }

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private LinkRepository linkRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private LinkUpdaterScheduler scheduler;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private KafkaConsumer<String, String> testConsumer;
    private BlockingQueue<LinkUpdateRequest> receivedMessages;

    @Configuration
    static class KafkaTestConfig {
        @Bean
        @Primary
        public org.apache.kafka.clients.admin.NewTopic notificationsTopic() {
            return new org.apache.kafka.clients.admin.NewTopic("link-updates", 1, (short) 1);
        }
    }

    @BeforeEach
    void setUp() throws Exception {
        wireMock.resetAll();

        jdbcTemplate.execute("TRUNCATE TABLE link_tags, subscriptions, links, chats RESTART IDENTITY CASCADE");

        receivedMessages = new LinkedBlockingQueue<>();
        Map<String, Object> config = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                KAFKA.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG,
                "test-group",
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,
                "earliest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class);
        testConsumer = new KafkaConsumer<>(config);
        testConsumer.subscribe(List.of("link-updates"));

        new Thread(() -> {
                    while (true) {
                        ConsumerRecords<String, String> records = testConsumer.poll(Duration.ofMillis(500));
                        records.forEach(record -> {
                            try {
                                LinkUpdateRequest request =
                                        objectMapper.readValue(record.value(), LinkUpdateRequest.class);
                                receivedMessages.offer(request);
                            } catch (Exception e) {
                                // ignore
                            }
                        });
                    }
                })
                .start();
    }

    @Test
    void shouldSendKafkaNotificationWhenLinkUpdated() throws Exception {
        Long chatId = 1L;
        chatRepository.save(new Chat(chatId));
        String url = "https://github.com/owner/repo";
        Link link = linkRepository.save(new Link(url));
        subscriptionRepository.save(new Subscription(chatId, link, Set.of()));

        link.setLastUpdated(Timestamp.from(Instant.parse("2025-04-10T00:00:00Z")));
        linkRepository.save(link);

        wireMock.stubFor(get("/repos/owner/repo")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"updated_at\":\"2025-04-11T12:00:00Z\"}")));

        wireMock.stubFor(get(urlPathMatching("/repos/owner/repo/issues.*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                [
                                  {
                                    "title": "Bug in code",
                                    "user": {"login": "testuser"},
                                    "created_at": "2025-04-11T10:00:00Z",
                                    "body": "This is a critical bug"
                                  }
                                ]
                                """)));

        wireMock.stubFor(get(urlPathMatching("/repos/owner/repo/pulls.*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("[]")));

        scheduler.update();

        await().atMost(10, TimeUnit.SECONDS).untilAsserted(() -> {
            LinkUpdateRequest received = receivedMessages.poll(1, TimeUnit.SECONDS);
            assertThat(received).isNotNull();
            assertThat(received.id()).isEqualTo(link.getId());
            assertThat(received.url()).isEqualTo(url);
            assertThat(received.tgChatIds()).containsExactly(chatId);
            assertThat(received.description()).contains("Bug in code");
        });
    }
}

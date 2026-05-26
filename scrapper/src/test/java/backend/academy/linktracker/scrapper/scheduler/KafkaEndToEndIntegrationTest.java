package backend.academy.linktracker.scrapper.scheduler;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import backend.academy.linktracker.avro.LinkUpdateEvent;
import backend.academy.linktracker.scrapper.ScrapperApplication;
import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import io.confluent.kafka.serializers.KafkaAvroDeserializer;
import io.confluent.kafka.serializers.KafkaAvroDeserializerConfig;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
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
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Slf4j
@SpringBootTest(classes = ScrapperApplication.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Testcontainers
@TestPropertySource(properties = "app.notification.mode=kafka")
class KafkaEndToEndIntegrationTest {

    private static final Network NETWORK = Network.newNetwork();

    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>(
                    DockerImageName.parse("postgres:17"))
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test")
            .withNetwork(NETWORK);

    private static final KafkaContainer KAFKA = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.4.0"))
            .withNetwork(NETWORK)
            .withNetworkAliases("kafka");

    private static final GenericContainer<?> SCHEMA_REGISTRY = new GenericContainer<>(
                    DockerImageName.parse("confluentinc/cp-schema-registry:7.8.0"))
            .withNetwork(NETWORK)
            .withExposedPorts(8085)
            .withEnv("SCHEMA_REGISTRY_KAFKASTORE_BOOTSTRAP_SERVERS", "PLAINTEXT://kafka:9092")
            .withEnv("SCHEMA_REGISTRY_HOST_NAME", "schema-registry")
            .withEnv("SCHEMA_REGISTRY_LISTENERS", "http://0.0.0.0:8085")
            .dependsOn(KAFKA);

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(WireMockConfiguration.wireMockConfig().dynamicPort())
            .build();

    static {
        POSTGRES.start();
        KAFKA.start();
        SCHEMA_REGISTRY.start();
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
        registry.add("app.github.base-url", () -> "http://localhost:" + wireMock.getPort());
        registry.add("app.kafka.topic.notifications", () -> "link-updates");
        registry.add(
                "spring.kafka.properties.schema.registry.url",
                () -> "http://" + SCHEMA_REGISTRY.getHost() + ":" + SCHEMA_REGISTRY.getFirstMappedPort());
        registry.add("app.kafka.topic.partitions", () -> "1");
        registry.add("app.kafka.topic.replication-factor", () -> "1");
        registry.add("spring.kafka.admin.auto-create", () -> "false");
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
    private JdbcTemplate jdbcTemplate;

    private KafkaConsumer<String, LinkUpdateEvent> testConsumer;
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
        log.info("Resetting WireMock and database...");
        wireMock.resetAll();
        jdbcTemplate.execute("TRUNCATE TABLE link_tags, subscriptions, links, chats RESTART IDENTITY CASCADE");

        String schemaRegistryUrl = "http://" + SCHEMA_REGISTRY.getHost() + ":" + SCHEMA_REGISTRY.getFirstMappedPort();
        log.info("Waiting for Schema Registry at {}", schemaRegistryUrl);

        HttpClient client = HttpClient.newHttpClient();
        await().atMost(90, TimeUnit.SECONDS).pollInterval(2, TimeUnit.SECONDS).until(() -> {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(schemaRegistryUrl + "/subjects"))
                        .timeout(Duration.ofSeconds(3))
                        .GET()
                        .build();
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 200) {
                    log.info("Schema Registry is ready");
                    return true;
                } else {
                    log.debug("Schema Registry returned {}, retrying...", response.statusCode());
                    return false;
                }
            } catch (Exception e) {
                log.debug("Schema Registry not yet available: {}", e.getMessage());
                return false;
            }
        });

        log.info("Creating Kafka consumer...");
        receivedMessages = new LinkedBlockingQueue<>();
        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers());
        config.put(ConsumerConfig.GROUP_ID_CONFIG, "test-group");
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, KafkaAvroDeserializer.class);
        config.put(KafkaAvroDeserializerConfig.SCHEMA_REGISTRY_URL_CONFIG, schemaRegistryUrl);
        config.put(KafkaAvroDeserializerConfig.SPECIFIC_AVRO_READER_CONFIG, true);

        testConsumer = new KafkaConsumer<>(config);
        testConsumer.subscribe(List.of("link-updates"));

        Thread consumerThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    ConsumerRecords<String, LinkUpdateEvent> records = testConsumer.poll(Duration.ofMillis(500));
                    records.forEach(record -> {
                        LinkUpdateEvent event = record.value();
                        LinkUpdateRequest request = new LinkUpdateRequest(
                                Long.valueOf(event.getId()),
                                event.getUrl().toString(),
                                event.getDescription().toString(),
                                event.getTgChatIds());
                        receivedMessages.offer(request);
                        log.debug("Received message: {}", request);
                    });
                } catch (Exception e) {
                    log.error("Error in Kafka consumer loop", e);
                }
            }
        });
        consumerThread.setDaemon(true);
        consumerThread.start();
        log.info("Kafka consumer started");
    }

    @Test
    void shouldSendKafkaNotificationWhenLinkUpdated() throws Exception {
        log.info("Starting test: shouldSendKafkaNotificationWhenLinkUpdated");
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

        log.info("Triggering scheduler update");
        scheduler.update();

        log.info("Waiting for Kafka message...");
        await().atMost(90, TimeUnit.SECONDS).untilAsserted(() -> {
            LinkUpdateRequest received = receivedMessages.poll(1, TimeUnit.SECONDS);
            assertThat(received).isNotNull();
            assertThat(received.id()).isEqualTo(link.getId());
            assertThat(received.url()).isEqualTo(url);
            assertThat(received.tgChatIds()).containsExactly(chatId);
            assertThat(received.description()).contains("Bug in code");
            log.info("Received expected message: {}", received);
        });
        log.info("Test completed successfully");
    }
}

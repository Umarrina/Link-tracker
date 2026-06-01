package backend.academy.linktracker.scrapper.resilience;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.annotation.DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD;

import backend.academy.linktracker.scrapper.IntegrationTestBase;
import backend.academy.linktracker.scrapper.client.sender.FallbackNotificationSender;
import backend.academy.linktracker.scrapper.client.sender.KafkaNotificationSender;
import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.*;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;

@DirtiesContext(classMode = AFTER_EACH_TEST_METHOD)
@TestPropertySource(properties = "app.notification.mode=http")
class FallbackTest extends IntegrationTestBase {

    private static final Logger log = LoggerFactory.getLogger(FallbackTest.class);

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @Autowired
    private FallbackNotificationSender fallbackSender;

    @Autowired
    private ObjectMapper objectMapper;

    private BlockingQueue<LinkUpdateRequest> receivedMessages;
    private KafkaConsumer<String, String> testConsumer;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("app.bot.base-url", wireMock::baseUrl);
        registry.add("resilience4j.circuitbreaker.instances.httpNotificationSender.failureRateThreshold", () -> "100");
    }

    @BeforeEach
    void setUp() throws Exception {
        // Создаём топик
        try (var admin =
                AdminClient.create(Map.of(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers()))) {
            admin.createTopics(List.of(new NewTopic("link-updates", 1, (short) 1)))
                    .all()
                    .get(10, TimeUnit.SECONDS);
            log.info("Topic 'link-updates' created");
        } catch (Exception e) {
            log.debug("Topic may already exist: {}", e.getMessage());
        }

        // Настройка consumer
        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers());
        config.put(ConsumerConfig.GROUP_ID_CONFIG, "fallback-test-group-" + System.currentTimeMillis());
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");

        testConsumer = new KafkaConsumer<>(config);
        testConsumer.subscribe(List.of("link-updates"));
        testConsumer.poll(Duration.ofMillis(100));
        testConsumer.commitSync();

        receivedMessages = new LinkedBlockingQueue<>();

        Thread consumerThread = new Thread(
                () -> {
                    while (!Thread.currentThread().isInterrupted()) {
                        try {
                            ConsumerRecords<String, String> records = testConsumer.poll(Duration.ofMillis(500));
                            records.forEach(record -> {
                                try {
                                    LinkUpdateRequest request =
                                            objectMapper.readValue(record.value(), LinkUpdateRequest.class);
                                    receivedMessages.offer(request);
                                } catch (Exception ignored) {
                                }
                            });
                        } catch (Exception ignored) {
                        }
                    }
                },
                "fallback-test-consumer");
        consumerThread.setDaemon(true);
        consumerThread.start();

        Thread.sleep(1000);
    }

    @Test
    void shouldFallbackToKafkaWhenHttpServerIsUnavailable() {
        wireMock.stubFor(post(urlEqualTo("/updates")).willReturn(aResponse().withStatus(500)));

        LinkUpdateRequest update = new LinkUpdateRequest(1L, "http://example.com", "desc", List.of(123L));
        fallbackSender.send(update);

        LinkUpdateRequest received = await().atMost(30, TimeUnit.SECONDS)
                .pollInterval(1, TimeUnit.SECONDS)
                .until(() -> receivedMessages.poll(), Objects::nonNull);

        assertThat(received.id()).isEqualTo(update.id());
    }

    @TestConfiguration
    static class FallbackTestConfig {

        @Bean
        public KafkaNotificationSender kafkaNotificationSender(
                KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
            return new KafkaNotificationSender(kafkaTemplate, objectMapper);
        }
    }
}

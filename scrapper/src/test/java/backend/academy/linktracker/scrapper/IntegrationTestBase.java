package backend.academy.linktracker.scrapper;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestKafkaNotificationSenderConfig.class)
public abstract class IntegrationTestBase {

    protected static final PostgreSQLContainer<?> POSTGRES;
    protected static final KafkaContainer KAFKA;
    protected static final GenericContainer<?> VALKEY;

    static {
        POSTGRES = new PostgreSQLContainer<>(DockerImageName.parse("postgres:17"))
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test")
            .withStartupAttempts(3)
            .withCommand("postgres -c max_connections=200");
        POSTGRES.start();

        KAFKA = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.4.0"))
            .withEnv("KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR", "1")
            .withEnv("KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR", "1")
            .withEnv("KAFKA_TRANSACTION_STATE_LOG_MIN_ISR", "1")
            .waitingFor(Wait.forLogMessage(".*started.*", 1))
            .withStartupTimeout(Duration.ofSeconds(90));
        KAFKA.start();

        VALKEY = new GenericContainer<>(DockerImageName.parse("valkey/valkey:8.0.1-alpine"))
            .withExposedPorts(6379)
            .waitingFor(Wait.forLogMessage(".*Ready to accept connections.*", 1))
            .withStartupTimeout(Duration.ofSeconds(30));
        VALKEY.start();
    }

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);

        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
        registry.add("spring.kafka.admin.replication-factor", () -> "1");
        registry.add("spring.kafka.producer.properties.default.replication.factor", () -> "1");
        registry.add("spring.kafka.topic.replication-factor", () -> "1");

        registry.add("app.notification.mode", () -> "http");
        registry.add("spring.data.redis.host", VALKEY::getHost);
        registry.add("spring.data.redis.port", () -> VALKEY.getMappedPort(6379));
        registry.add("spring.data.redis.cluster.enabled", () -> "false");
        registry.add("spring.jpa.open-in-view", () -> "false");
    }

    @BeforeEach
    void cleanDatabase() {
        await().atMost(60, TimeUnit.SECONDS)
            .pollInterval(1, TimeUnit.SECONDS)
            .until(() -> {
                try {
                    jdbcTemplate.execute("SELECT 1");
                    return true;
                } catch (Exception e) {
                    return false;
                }
            });
        jdbcTemplate.execute("TRUNCATE TABLE link_tags, subscriptions, links, chats RESTART IDENTITY CASCADE");
    }
}

package backend.academy.linktracker.scrapper;

import static org.awaitility.Awaitility.await;

import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@EnableCaching
public abstract class IntegrationTestBase {

    protected static final PostgreSQLContainer<?> POSTGRES;
    protected static final KafkaContainer KAFKA;
    protected static final GenericContainer<?> VALKEY;

    static {
        POSTGRES = new PostgreSQLContainer<>(DockerImageName.parse("postgres:17"))
                .withDatabaseName("testdb")
                .withUsername("test")
                .withPassword("test");
        POSTGRES.start();

        KAFKA = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.4.0"));
        KAFKA.start();

        VALKEY = new GenericContainer<>(DockerImageName.parse("valkey/valkey:8.0.1-alpine"))
                .withExposedPorts(6379)
                .waitingFor(Wait.forListeningPort());
        VALKEY.start();
    }

    @Autowired(required = false)
    protected JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
        registry.add("app.kafka.topic.replication-factor", () -> "1");

        registry.add("spring.data.redis.cluster.enabled", () -> "false");
        registry.add("spring.data.redis.host", VALKEY::getHost);
        registry.add("spring.data.redis.port", () -> VALKEY.getMappedPort(6379));
        registry.add("spring.cache.type", () -> "redis");
        registry.add("spring.data.redis.repositories.enabled", () -> "false");

        registry.add("app.access-type", () -> "ORM");
    }

    @BeforeEach
    void cleanDatabase() {
        if (jdbcTemplate == null) return;
        await().atMost(60, TimeUnit.SECONDS).pollInterval(1, TimeUnit.SECONDS).until(() -> {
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

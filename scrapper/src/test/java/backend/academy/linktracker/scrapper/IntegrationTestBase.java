package backend.academy.linktracker.scrapper;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class IntegrationTestBase {

    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    static {
        POSTGRES.start();
    }

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.liquibase.enabled", () -> "true");
        registry.add("spring.liquibase.change-log", () -> "classpath:db/changelog/db.changelog-master.xml");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "none");
        registry.add("app.bot.base-url", () -> "http://localhost:8080");
        registry.add("app.github.token", () -> "dummy-github-token");
        registry.add("app.stackoverflow.key", () -> "dummy-stackoverflow-key");
        registry.add("app.stackoverflow.access-token", () -> "dummy-stackoverflow-access-token");
        registry.add("app.scheduler.interval", () -> "60000");
        registry.add("app.scheduler.batch-size", () -> "100");
        registry.add("app.scheduler.threads", () -> "1");
        registry.add("app.scheduler.preview-max-length", () -> "200");
    }

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.execute("TRUNCATE TABLE link_tags, subscriptions, links, chats RESTART IDENTITY CASCADE");
    }
}

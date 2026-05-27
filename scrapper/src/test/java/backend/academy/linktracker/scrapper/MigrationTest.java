package backend.academy.linktracker.scrapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

public class MigrationTest extends IntegrationTestBase {

    @Autowired
    private DataSource dataSource;

    @Test
    void testMigrationsCreateApplied() {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        List<String> tables = jdbcTemplate.queryForList(
                "select table_name from INFORMATION_SCHEMA.TABLES where table_schema = 'public'", String.class);
        List<String> appTables =
                tables.stream().filter(t -> !gitt.startsWith("databasechangelog")).toList();
        assertThat(appTables).containsExactlyInAnyOrder("chats", "links", "subscriptions", "link_tags", "outbox");

        List<String> indexes =
                jdbcTemplate.queryForList("select indexname from pg_indexes where schemaname = 'public'", String.class);
        assertThat(indexes).contains("idx_links_url", "idx_subscription_chat_id", "idx_subscription_link_id");
    }

    @Test
    void testMigrationsIndexApplied() {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);

        List<String> indexes =
                jdbcTemplate.queryForList("select indexname from pg_indexes where schemaname = 'public'", String.class);
        assertThat(indexes)
                .contains(
                        "idx_links_url",
                        "idx_subscription_chat_id",
                        "idx_subscription_link_id",
                        "idx_link_tags_chat_links");
    }
}

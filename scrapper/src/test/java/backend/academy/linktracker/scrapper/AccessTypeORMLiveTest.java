package backend.academy.linktracker.scrapper;

import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.adapters.ChatRepositoryJPAAdapter;
import backend.academy.linktracker.scrapper.repository.sql.ChatRepositorySQL;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import static org.assertj.core.api.Assertions.assertThat;

public class AccessTypeSwitchTest {

    @SpringBootTest(properties = "app.access-type=ORM")
    static class OrmTest {
        @Autowired private ChatRepository chatRepository;
        @Test
        void shouldUseJpaAdapter() {
            assertThat(chatRepository).isInstanceOf(ChatRepositoryJPAAdapter.class);
        }
    }

    @SpringBootTest(properties = "app.access-type=SQL")
    static class SqlTest {
        @Autowired private ChatRepository chatRepository;
        @Test
        void shouldUseSqlAdapter() {
            assertThat(chatRepository).isInstanceOf(ChatRepositorySQL.class);
        }
    }
}

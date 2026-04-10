package backend.academy.linktracker.scrapper;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.sql.ChatRepositorySQL;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "app.access-type=SQL")
public class AccessTypeSQLLiveTest extends IntegrationTestBase {

    @Autowired
    private ChatRepository chatRepository;

    @Test
    void shouldUseSqlAdapter() {
        assertThat(chatRepository).isInstanceOf(ChatRepositorySQL.class);
    }
}

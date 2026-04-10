package backend.academy.linktracker.scrapper;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.adapters.ChatRepositoryJPAAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "app.access-type=ORM")
public class AccessTypeORMLiveTest extends IntegrationTestBase {

    @Autowired
    private ChatRepository chatRepository;

    @Test
    void shouldUseJpaAdapter() {
        assertThat(chatRepository).isInstanceOf(ChatRepositoryJPAAdapter.class);
    }
}

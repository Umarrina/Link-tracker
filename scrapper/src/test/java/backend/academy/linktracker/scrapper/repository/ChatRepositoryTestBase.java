package backend.academy.linktracker.scrapper.repository;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.scrapper.IntegrationTestBase;
import backend.academy.linktracker.scrapper.model.Chat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

public class ChatRepositoryTestBase extends IntegrationTestBase {
    @Autowired
    protected ChatRepository chatRepository;

    @Test
    void saveAndFind() {
        Long id = 1l;
        Chat chat = chatRepository.save(new Chat(id));
        assertThat(chat.getId()).isEqualTo(id);

        var found = chatRepository.findById(id);
        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(id);
    }

    @Test
    void oneIsExistByIdAndTwoNotExistById() {
        Long id = 1l;
        Long id2 = 2l;
        chatRepository.save(new Chat(id));
        assertThat(chatRepository.existsById(id)).isTrue();
        assertThat(chatRepository.existsById(id2)).isFalse();
    }

    @Test
    void deleteById() {
        Long id = 1l;
        chatRepository.save(new Chat(id));
        chatRepository.deleteById(id);
        assertThat(chatRepository.existsById(id)).isFalse();
    }
}

@TestPropertySource(properties = "app.access-type=SQL")
class ChatRepositorySQLTest extends ChatRepositoryTestBase {}

@TestPropertySource(properties = "app.access-type=ORM")
class ChatRepositoryJPATest extends ChatRepositoryTestBase {}

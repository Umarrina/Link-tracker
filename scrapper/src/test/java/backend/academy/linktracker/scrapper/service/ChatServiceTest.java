package backend.academy.linktracker.scrapper.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.repository.inMemory.ChatRepositoryInMemory;
import backend.academy.linktracker.scrapper.repository.inMemory.SubscriptionRepositoryInMemory;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ChatServiceTest {

    @Mock
    private ChatRepositoryInMemory chatRepositoryInMemory;

    @Mock
    private SubscriptionRepositoryInMemory subscriptionRepositoryInMemory;

    @InjectMocks
    private ChatService chatService;

    private final Long chatId = 1L;

    @Test
    void register_shouldSaveNewChat_whenChatDoesNotExist() {
        // ARRANGE
        when(chatRepositoryInMemory.existsById(chatId)).thenReturn(false);

        // ACT
        chatService.register(chatId);

        // ASSERT
        verify(chatRepositoryInMemory).save(any(Chat.class));
    }

    @Test
    void register_shouldNotSave_whenChatAlreadyExists() {
        // ARRANGE
        when(chatRepositoryInMemory.existsById(chatId)).thenReturn(true);

        // ACT
        chatService.register(chatId);

        // ASSERT
        verify(chatRepositoryInMemory, never()).save(any(Chat.class));
    }

    @Test
    void delete_shouldThrowChatNotFoundException_whenChatNotFound() {
        // ARRANGE
        when(chatRepositoryInMemory.findById(chatId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThatThrownBy(() -> chatService.delete(chatId))
            .isInstanceOf(ChatNotFoundException.class);
    }

    @Test
    void delete_shouldRemoveChatAndSubscriptions() {
        // ARRANGE
        Chat chat = new Chat(chatId);
        when(chatRepositoryInMemory.findById(chatId)).thenReturn(Optional.of(chat));

        // ACT
        chatService.delete(chatId);

        // ASSERT
        verify(subscriptionRepositoryInMemory).deleteByChatId(chatId);
        verify(chatRepositoryInMemory).deleteById(chatId);
    }

    @Test
    void getAllChats_shouldReturnAllChats() {
        // ACT
        chatService.getAllChats();

        // ASSERT
        verify(chatRepositoryInMemory).findAll();
    }
}

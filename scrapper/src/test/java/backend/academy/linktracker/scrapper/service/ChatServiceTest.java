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
        when(chatRepositoryInMemory.existsById(chatId)).thenReturn(false);

        chatService.register(chatId);

        verify(chatRepositoryInMemory).save(any(Chat.class));
    }

    @Test
    void register_shouldNotSave_whenChatAlreadyExists() {
        when(chatRepositoryInMemory.existsById(chatId)).thenReturn(true);

        chatService.register(chatId);

        verify(chatRepositoryInMemory, never()).save(any(Chat.class));
    }

    @Test
    void delete_shouldThrowChatNotFoundException_whenChatNotFound() {
        when(chatRepositoryInMemory.findById(chatId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> chatService.delete(chatId)).isInstanceOf(ChatNotFoundException.class);
    }

    @Test
    void delete_shouldRemoveChatAndSubscriptions() {
        Chat chat = new Chat(chatId);
        when(chatRepositoryInMemory.findById(chatId)).thenReturn(Optional.of(chat));

        chatService.delete(chatId);

        verify(subscriptionRepositoryInMemory).deleteByChatId(chatId);
        verify(chatRepositoryInMemory).deleteById(chatId);
    }

    @Test
    void getAllChats_shouldReturnAllChats() {
        chatService.getAllChats();
        verify(chatRepositoryInMemory).findAll();
    }
}

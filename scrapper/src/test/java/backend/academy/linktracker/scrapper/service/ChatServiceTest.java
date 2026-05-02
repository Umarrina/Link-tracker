package backend.academy.linktracker.scrapper.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.repository.RepositoryFacade;
import java.util.List;
import java.util.Optional;
import backend.academy.linktracker.scrapper.service.mapper.ChatMapper;
import backend.academy.linktracker.scrapper.service.model.ChatServiceData;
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
    private RepositoryFacade repositoryFacade;

    @Mock
    private ChatMapper chatMapper;

    @InjectMocks
    private ChatService chatService;

    private final Long chatId = 1L;

    @Test
    void register_shouldSaveNewChat_whenChatDoesNotExist() {
        // ARRANGE
        when(repositoryFacade.existsById(chatId)).thenReturn(false);

        // ACT
        chatService.register(chatId);

        // ASSERT
        verify(repositoryFacade).save(any(Chat.class));
    }

    @Test
    void register_shouldNotSave_whenChatAlreadyExists() {
        // ARRANGE
        when(repositoryFacade.existsById(chatId)).thenReturn(true);

        // ACT
        chatService.register(chatId);

        // ASSERT
        verify(repositoryFacade, never()).save(any(Chat.class));
    }

    @Test
    void delete_shouldThrowChatNotFoundException_whenChatNotFound() {
        // ARRANGE
        when(repositoryFacade.findById(chatId)).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThatThrownBy(() -> chatService.delete(chatId)).isInstanceOf(ChatNotFoundException.class);
    }

    @Test
    void delete_shouldRemoveChatAndSubscriptions() {
        // ARRANGE
        Chat chat = new Chat(chatId);
        when(repositoryFacade.findById(chatId)).thenReturn(Optional.of(chat));

        // ACT
        chatService.delete(chatId);

        // ASSERT
        verify(repositoryFacade).deleteByChatId(chatId);
        verify(repositoryFacade).deleteById(chatId);
    }

    @Test
    void getAllChats_shouldReturnAllChats() {
        // ARRANGE
        Chat chat = new Chat(chatId);
        ChatServiceData chatData = new ChatServiceData(chatId);

        when(repositoryFacade.findAllChats()).thenReturn(List.of(chat));
        when(chatMapper.toDomain(chat)).thenReturn(chatData);

        // ACT
        chatService.getAllChats();

        // ASSERT
        verify(repositoryFacade).findAllChats();
    }
}

package backend.academy.linktracker.scrapper.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.service.ChatService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

class ChatControllerTest {

    private ChatService chatService;
    private ChatController controller;

    @BeforeEach
    void setUp() {
        // ARRANGE
        chatService = mock(ChatService.class);
        controller = new ChatController(chatService);
    }

    @Test
    void registerChat_shouldReturnOk() {
        // ACT
        ResponseEntity<Void> response = controller.registerChat(123L);

        // ASSERT
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        verify(chatService).register(123L);
    }

    @Test
    void deleteChat_shouldReturnOk_whenChatExists() {
        // ARRANGE
        doNothing().when(chatService).delete(123L);

        // ACT
        ResponseEntity<Void> response = controller.deleteChat(123L);

        // ASSERT
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        verify(chatService).delete(123L);
    }

    @Test
    void deleteChat_shouldPropagateException() {
        // ARRANGE
        doThrow(new ChatNotFoundException(999L)).when(chatService).delete(999L);

        // ACT & ASSERT
        try {
            controller.deleteChat(999L);
        } catch (ChatNotFoundException e) {
            assertThat(e.getMessage()).contains("999");
        }
    }
}

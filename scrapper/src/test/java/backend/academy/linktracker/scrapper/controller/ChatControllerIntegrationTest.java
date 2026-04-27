package backend.academy.linktracker.scrapper.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.service.ChatService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class ChatControllerIntegrationTest {

    @Mock
    private ChatService chatService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        // ARRANGE
        ChatController controller = new ChatController(chatService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
    }

    @Test
    void registerChat_shouldReturn200() throws Exception {
        // ARRANGE
        doNothing().when(chatService).register(123L);

        // ACT
        mockMvc.perform(post("/tg-chat/123"))
            .andExpect(status().isOk());

        // ASSERT
        verify(chatService).register(123L);
    }

    @Test
    void deleteChat_shouldReturn200() throws Exception {
        // ARRANGE
        doNothing().when(chatService).delete(123L);

        // ACT
        mockMvc.perform(delete("/tg-chat/123"))
            .andExpect(status().isOk());

        // ASSERT
        verify(chatService).delete(123L);
    }

    @Test
    void deleteChat_shouldReturn404_whenChatNotFound() throws Exception {
        // ARRANGE
        doThrow(new ChatNotFoundException(999L)).when(chatService).delete(999L);

        // ACT
        mockMvc.perform(delete("/tg-chat/999"))
            .andExpect(status().isNotFound());
    }
}

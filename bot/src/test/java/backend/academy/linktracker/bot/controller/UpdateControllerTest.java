package backend.academy.linktracker.bot.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.service.MessageSender;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class UpdateControllerTest {

    private MockMvc mockMvc;
    private MessageSender messageSender;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        messageSender = mock(MessageSender.class);
        objectMapper = new ObjectMapper();
        UpdateController controller = new UpdateController(messageSender);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void shouldReturn200ForValidUpdate() throws Exception {
        LinkUpdate update = new LinkUpdate(1L, "https://github.com/user/repo", "description", List.of(123L, 456L));

        mockMvc.perform(post("/updates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk());

        verify(messageSender, times(2)).send(anyLong(), anyString());
    }

    @Test
    void shouldReturn400ForInvalidUpdate() throws Exception {
        LinkUpdate invalidUpdate = new LinkUpdate(null, "", "desc", List.of(123L));

        mockMvc.perform(post("/updates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidUpdate)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(messageSender);
    }
}

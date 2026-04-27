package backend.academy.linktracker.bot.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import backend.academy.linktracker.bot.BaseBotUnitTest;
import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.dto.LinkUpdateService;
import backend.academy.linktracker.bot.service.UpdateService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class UpdateControllerTest extends BaseBotUnitTest {

    private MockMvc mockMvc;
    private UpdateService updateService;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        // ARRANGE
        updateService = mock(UpdateService.class);
        objectMapper = new ObjectMapper();
        UpdateController controller = new UpdateController(updateService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void shouldReturn200ForValidUpdate() throws Exception {
        // ARRANGE
        LinkUpdate update = new LinkUpdate(1L, "https://github.com/user/repo", "description", List.of(123L, 456L));
        // ACT
        mockMvc.perform(post("/updates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk());
        // ASSERT
        verify(updateService, times(1)).processUpdate(any(LinkUpdateService.class));
    }

    @Test
    void shouldReturn400ForInvalidUpdate() throws Exception {
        // ARRANGE
        LinkUpdate invalidUpdate = new LinkUpdate(null, "", "desc", List.of(123L));
        // ACT
        mockMvc.perform(post("/updates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidUpdate)))
                .andExpect(status().isBadRequest());
        // ASSERT
        verifyNoInteractions(updateService);
    }
}

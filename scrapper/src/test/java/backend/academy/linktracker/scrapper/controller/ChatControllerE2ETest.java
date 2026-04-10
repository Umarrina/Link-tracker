package backend.academy.linktracker.scrapper.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import backend.academy.linktracker.scrapper.IntegrationTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class ChatControllerE2ETest extends IntegrationTestBase {

    @Autowired
    private ChatController chatController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(chatController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void registerAndDeleteChat() throws Exception {
        mockMvc.perform(post("/tg-chat/300")).andExpect(status().isOk());
        mockMvc.perform(delete("/tg-chat/300")).andExpect(status().isOk());
        mockMvc.perform(delete("/tg-chat/300")).andExpect(status().isNotFound());
    }
}

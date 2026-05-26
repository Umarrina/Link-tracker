package backend.academy.linktracker.scrapper.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import backend.academy.linktracker.scrapper.IntegrationTestBase;
import backend.academy.linktracker.scrapper.dto.request.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.request.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@TestPropertySource(properties = "spring.cache.type=none")
class LinkControllerE2ETest extends IntegrationTestBase {

    @Autowired
    private LinkController linkController;

    @Autowired
    private ChatRepository chatRepository;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(linkController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void fullLifecycle() throws Exception {
        chatRepository.save(new Chat(200L));

        AddLinkRequest add = new AddLinkRequest("https://github.com/e2e/repo", Set.of("e2e"), Set.of());
        mockMvc.perform(post("/links")
                        .header("Tg-Chat-Id", "200")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(add)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("https://github.com/e2e/repo"));

        mockMvc.perform(get("/links").header("Tg-Chat-Id", "200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.links[0].url").value("https://github.com/e2e/repo"))
                .andExpect(jsonPath("$.links[0].tags[0]").value("e2e"));

        RemoveLinkRequest del = new RemoveLinkRequest("https://github.com/e2e/repo");
        mockMvc.perform(delete("/links")
                        .header("Tg-Chat-Id", "200")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(del)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/links").header("Tg-Chat-Id", "200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.links").isEmpty());
    }
}

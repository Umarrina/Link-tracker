package backend.academy.linktracker.scrapper.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import backend.academy.linktracker.scrapper.dto.request.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.request.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.LinkNotFoundException;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.service.LinkService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class LinkControllerIntegrationTest {

    @Mock
    private LinkService linkService;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        // ARRANGE
        LinkController controller = new LinkController(linkService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getLinks_shouldReturnList() throws Exception {
        // ARRANGE
        var links = List.of(new LinkResponse(1L, "url", Set.of("tag")));
        when(linkService.getLinks(1L, null)).thenReturn(links);

        // ACT
        mockMvc.perform(get("/links").header("Tg-Chat-Id", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.links[0].url").value("url"));
    }

    @Test
    void getLinks_shouldReturn404_whenChatNotFound() throws Exception {
        // ARRANGE
        when(linkService.getLinks(999L, null)).thenThrow(new ChatNotFoundException(999L));

        // ACT
        mockMvc.perform(get("/links").header("Tg-Chat-Id", 999L)).andExpect(status().isNotFound());
    }

    @Test
    void addLink_shouldReturn200() throws Exception {
        // ARRANGE
        AddLinkRequest request = new AddLinkRequest("url", Set.of("work"));
        Link link = new Link("url");
        when(linkService.addLink(eq(1L), eq("url"), eq(Set.of("work")))).thenReturn(link);

        // ACT
        mockMvc.perform(post("/links")
                        .header("Tg-Chat-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("url"));
    }

    @Test
    void addLink_shouldReturn409_whenAlreadyExists() throws Exception {
        // ARRANGE
        AddLinkRequest request = new AddLinkRequest("url", Set.of("work"));
        when(linkService.addLink(eq(1L), eq("url"), anySet())).thenThrow(new LinkAlreadyExistsException("url"));

        // ACT
        mockMvc.perform(post("/links")
                        .header("Tg-Chat-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void deleteLink_shouldReturn200() throws Exception {
        // ARRANGE
        RemoveLinkRequest request = new RemoveLinkRequest("url");
        doNothing().when(linkService).removeLink(1L, "url");

        // ACT
        mockMvc.perform(delete("/links")
                        .header("Tg-Chat-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("url"));
    }

    @Test
    void deleteLink_shouldReturn404_whenLinkNotFound() throws Exception {
        // ARRANGE
        RemoveLinkRequest request = new RemoveLinkRequest("url");
        doThrow(new LinkNotFoundException("url")).when(linkService).removeLink(1L, "url");

        // ACT
        mockMvc.perform(delete("/links")
                        .header("Tg-Chat-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteLink_shouldReturn404_whenChatNotFound() throws Exception {
        // ARRANGE
        RemoveLinkRequest request = new RemoveLinkRequest("url");
        doThrow(new ChatNotFoundException(999L)).when(linkService).removeLink(999L, "url");

        // ACT
        mockMvc.perform(delete("/links")
                        .header("Tg-Chat-Id", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void getLinks_shouldReturnErrorWithApiErrorResponseStructure() throws Exception {
        // ARRANGE
        when(linkService.getLinks(999L, null)).thenThrow(new ChatNotFoundException(999L));

        // ACT
        mockMvc.perform(get("/links").header("Tg-Chat-Id", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.description").exists())
                .andExpect(jsonPath("$.code").value("CHAT_NOT_FOUND"))
                .andExpect(jsonPath("$.exceptionName").exists())
                .andExpect(jsonPath("$.exceptionMessage").exists())
                .andExpect(jsonPath("$.stacktrace").isArray());
    }
}

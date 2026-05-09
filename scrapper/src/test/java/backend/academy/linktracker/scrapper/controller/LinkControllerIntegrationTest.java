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
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.service.mapper.LinkMapper;
import backend.academy.linktracker.scrapper.service.model.LinkServiceData;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.OffsetDateTime;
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

    @Mock
    private LinkMapper linkMapper;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        LinkController controller = new LinkController(linkService, linkMapper);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getLinks_shouldReturnList() throws Exception {
        // ARRANGEin
        LinkServiceData data = new LinkServiceData(1L, "url", Timestamp.from(Instant.now()), Set.of("tag"), 1L);
        List<LinkServiceData> serviceData = List.of(data);
        when(linkService.getLinks(1L)).thenReturn(serviceData);
        when(linkMapper.toResponse(data)).thenReturn(new LinkResponse(1L, "url", Set.of("tag")));

        // ACT
        mockMvc.perform(get("/links").header("Tg-Chat-Id", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.links[0].url").value("url"));
    }

    @Test
    void getLinks_shouldReturn404_whenChatNotFound() throws Exception {
        when(linkService.getLinks(999L)).thenThrow(new ChatNotFoundException(999L));
        mockMvc.perform(get("/links").header("Tg-Chat-Id", 999L)).andExpect(status().isNotFound());
    }

    @Test
    void addLink_shouldReturn200() throws Exception {
        AddLinkRequest request = new AddLinkRequest("url", Set.of("work"), Set.of());

        LinkServiceData data = new LinkServiceData(1L, "url", Timestamp.from(Instant.now()), Set.of("work"), 1L);
        when(linkService.addLink(eq(1L), eq("url"), eq(Set.of("work")))).thenReturn(data);
        when(linkMapper.toResponse(data)).thenReturn(new LinkResponse(1L, "url", Set.of("work")));

        mockMvc.perform(post("/links")
                        .header("Tg-Chat-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("url"));
    }

    @Test
    void addLink_shouldReturn409_whenAlreadyExists() throws Exception {
        AddLinkRequest request = new AddLinkRequest("url", Set.of("work"), Set.of());
        when(linkService.addLink(eq(1L), eq("url"), eq(Set.of("work"))))
                .thenThrow(new LinkAlreadyExistsException("url"));

        mockMvc.perform(post("/links")
                        .header("Tg-Chat-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void deleteLink_shouldReturn200() throws Exception {
        RemoveLinkRequest request = new RemoveLinkRequest("url");
        doNothing().when(linkService).removeLink(1L, "url");

        mockMvc.perform(delete("/links")
                        .header("Tg-Chat-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("url"));
    }

    @Test
    void deleteLink_shouldReturn404_whenLinkNotFound() throws Exception {
        RemoveLinkRequest request = new RemoveLinkRequest("url");
        doThrow(new LinkNotFoundException("url")).when(linkService).removeLink(1L, "url");

        mockMvc.perform(delete("/links")
                        .header("Tg-Chat-Id", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteLink_shouldReturn404_whenChatNotFound() throws Exception {
        RemoveLinkRequest request = new RemoveLinkRequest("url");
        doThrow(new ChatNotFoundException(999L)).when(linkService).removeLink(999L, "url");

        mockMvc.perform(delete("/links")
                        .header("Tg-Chat-Id", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void getLinks_shouldReturnErrorWithApiErrorResponseStructure() throws Exception {
        when(linkService.getLinks(999L)).thenThrow(new ChatNotFoundException(999L));

        mockMvc.perform(get("/links").header("Tg-Chat-Id", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.description").exists())
                .andExpect(jsonPath("$.code").value("CHAT_NOT_FOUND"))
                .andExpect(jsonPath("$.exceptionName").exists())
                .andExpect(jsonPath("$.exceptionMessage").exists())
                .andExpect(jsonPath("$.stacktrace").isArray());
    }
}

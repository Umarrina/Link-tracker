package backend.academy.linktracker.scrapper.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.dto.request.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import backend.academy.linktracker.scrapper.dto.response.ListLinksResponse;
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.service.mapper.LinkMapper;
import backend.academy.linktracker.scrapper.service.model.LinkServiceData;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

class LinkControllerTest {

    private LinkService linkService;
    private LinkController controller;
    private LinkMapper mapper;

    private final Long chatId = 1L;
    private final String url = "https://github.com/owner/repo";
    private final Set<String> tags = Set.of("work");

    @BeforeEach
    void setUp() {
        // ARRANGE
        linkService = mock(LinkService.class);
        mapper = mock(LinkMapper.class);

        controller = new LinkController(linkService, mapper);
    }

    @Test
    void getLinks_shouldReturnList() {
        // ARRANGE
        LinkServiceData data = new LinkServiceData(1L, url, Timestamp.from(Instant.now()), tags, chatId);
        List<LinkServiceData> serviceData = List.of(data);
        when(linkService.getLinks(chatId)).thenReturn(serviceData);
        when(mapper.toResponse(data)).thenReturn(new LinkResponse(1L, url, tags));

        // ACT
        ResponseEntity<ListLinksResponse> response = controller.getLinks(chatId);

        // ASSERT
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody().links()).hasSize(1);
    }

    @Test
    void getLinks_shouldReturnEmptyList() {
        // ARRANGE
        when(linkService.getLinks(chatId)).thenReturn(List.of());

        // ACT
        ResponseEntity<ListLinksResponse> response = controller.getLinks(chatId);

        // ASSERT
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody().links()).isEmpty();
    }

    @Test
    void addLink_shouldReturnLink() {
        // ARRANGE
        AddLinkRequest request = new AddLinkRequest(url, tags, Set.of());
        LinkServiceData data = new LinkServiceData(1L, url, Timestamp.from(Instant.now()), tags, chatId);
        when(linkService.addLink(chatId, url, tags)).thenReturn(data);
        when(mapper.toResponse(data)).thenReturn(new LinkResponse(1L, url, tags));

        // ACT
        ResponseEntity<LinkResponse> response = controller.addLink(chatId, request);

        // ASSERT
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody().url()).isEqualTo(url);
    }
}

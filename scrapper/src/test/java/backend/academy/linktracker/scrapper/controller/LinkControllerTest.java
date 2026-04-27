package backend.academy.linktracker.scrapper.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.dto.request.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import backend.academy.linktracker.scrapper.dto.response.ListLinksResponse;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.service.LinkService;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

class LinkControllerTest {

    private LinkService linkService;
    private LinkController controller;

    private final Long chatId = 1L;
    private final String url = "https://github.com/owner/repo";
    private final Set<String> tags = Set.of("work");

    @BeforeEach
    void setUp() {
        // ARRANGE
        linkService = mock(LinkService.class);
        controller = new LinkController(linkService);
    }

    @Test
    void getLinks_shouldReturnList() {
        // ARRANGE
        List<LinkResponse> links = List.of(new LinkResponse(1L, url, tags));
        when(linkService.getLinks(chatId, null)).thenReturn(links);

        // ACT
        ResponseEntity<ListLinksResponse> response = controller.getLinks(chatId, null);

        // ASSERT
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody().links()).hasSize(1);
    }

    @Test
    void getLinks_shouldReturnEmptyList() {
        // ARRANGE
        when(linkService.getLinks(chatId, null)).thenReturn(List.of());

        // ACT
        ResponseEntity<ListLinksResponse> response = controller.getLinks(chatId, null);

        // ASSERT
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody().links()).isEmpty();
    }

    @Test
    void addLink_shouldReturnLink() {
        // ARRANGE
        AddLinkRequest request = new AddLinkRequest(url, tags);
        Link link = new Link(url);
        when(linkService.addLink(chatId, url, tags)).thenReturn(link);

        // ACT
        ResponseEntity<LinkResponse> response = controller.addLink(chatId, request);

        // ASSERT
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody().url()).isEqualTo(url);
    }
}

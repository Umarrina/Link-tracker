package backend.academy.linktracker.scrapper.controller;

import backend.academy.linktracker.scrapper.dto.request.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.request.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import backend.academy.linktracker.scrapper.dto.response.ListLinksResponse;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.service.LinkService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/links")
public class LinkController {
    private final LinkService linkService;

    public LinkController(LinkService linkService) {
        this.linkService = linkService;
    }

    @GetMapping
    public ResponseEntity<ListLinksResponse> getLinks(
            @RequestHeader("Tg-chat-id") Long chatId,
            @RequestParam(required = false) String tag) {
        List<LinkResponse> links = linkService.getLinks(chatId, tag);
        return ResponseEntity.ok(new ListLinksResponse(links));
    }

    @PostMapping
    public ResponseEntity<LinkResponse> addLink(
            @RequestHeader("Tg-chat-id") Long chatId,
            @Valid @RequestBody AddLinkRequest request) {
        Link link = linkService.addLink(chatId, request.link(), request.tags());
        return ResponseEntity.ok(new LinkResponse(link.getId(), link.getUrl(), request.tags(), List.of()));
    }

    @DeleteMapping
    public ResponseEntity<LinkResponse> deleteLink(
            @RequestHeader("Tg-chat-id") Long chatId,
            @Valid @RequestBody RemoveLinkRequest request) {
        linkService.removeLink(chatId, request.link());
        return ResponseEntity.ok(new LinkResponse(null, request.link(), null, List.of()));
    }
}

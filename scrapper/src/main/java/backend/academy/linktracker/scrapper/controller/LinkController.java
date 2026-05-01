package backend.academy.linktracker.scrapper.controller;

import backend.academy.linktracker.scrapper.dto.request.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.request.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import backend.academy.linktracker.scrapper.dto.response.ListLinksResponse;
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.service.mapper.LinkMapper;
import backend.academy.linktracker.scrapper.service.model.LinkServiceData;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/links")
public class LinkController {

    private final LinkService linkService;
    private final LinkMapper mapper;

    public LinkController(LinkService linkService, LinkMapper mapper) {
        this.linkService = linkService;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<ListLinksResponse> getLinks(
        @RequestHeader("Tg-Chat-Id") Long chatId,
        @RequestParam(required = false) String tag) {
        List<LinkServiceData> domains = linkService.getLinks(chatId, tag);
        List<LinkResponse> responses = domains.stream()
            .map(mapper::toResponse)
            .collect(Collectors.toList());
        return ResponseEntity.ok(new ListLinksResponse(responses));
    }

    @PostMapping
    public ResponseEntity<LinkResponse> addLink(
        @RequestHeader("Tg-Chat-Id") Long chatId,
        @Valid @RequestBody AddLinkRequest request) {
        LinkServiceData domain = linkService.addLink(chatId, request.link(), request.tags());
        return ResponseEntity.ok(mapper.toResponse(domain));
    }

    @DeleteMapping
    public ResponseEntity<LinkResponse> deleteLink(
        @RequestHeader("Tg-Chat-Id") Long chatId,
        @Valid @RequestBody RemoveLinkRequest request) {
        linkService.removeLink(chatId, request.link());
        return ResponseEntity.ok(new LinkResponse(null, request.link(), null, List.of()));
    }
}

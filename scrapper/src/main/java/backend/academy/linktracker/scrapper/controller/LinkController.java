package backend.academy.linktracker.scrapper.controller;

import backend.academy.linktracker.scrapper.dto.request.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.request.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.dto.response.ApiErrorResponse;
import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import backend.academy.linktracker.scrapper.dto.response.ListLinksResponse;
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.service.mapper.LinkMapper;
import backend.academy.linktracker.scrapper.service.model.LinkServiceData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/links")
@RequiredArgsConstructor
public class LinkController {

    private final LinkService linkService;
    private final LinkMapper mapper;

    @GetMapping
    @Operation(summary = "Получить все отслеживаемые ссылки для чата")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "Ссылки успешно получены"),
                @ApiResponse(responseCode = "404", description = "Чат не найден", content = @Content)
            })
    @Cacheable(value = "userLinks", key = "#chatId")
    public ResponseEntity<ListLinksResponse> getLinks(@RequestHeader("Tg-Chat-Id") Long chatId) {
        List<LinkServiceData> domains = linkService.getLinks(chatId);
        List<LinkResponse> responses = domains.stream().map(mapper::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(new ListLinksResponse(responses));
    }

    @PostMapping
    @Operation(summary = "Добавить ссылку для отслеживания")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "Ссылка успешно добавлена"),
                @ApiResponse(
                        responseCode = "400",
                        description = "Некорректный запрос (невалидная ссылка или неподдерживаемый ресурс)"),
                @ApiResponse(responseCode = "404", description = "Чат не найден"),
                @ApiResponse(responseCode = "409", description = "Ссылка уже отслеживается")
            })
    public ResponseEntity<LinkResponse> addLink(
            @RequestHeader("Tg-Chat-Id") Long chatId, @Valid @RequestBody AddLinkRequest request) {
        LinkServiceData domain = linkService.addLink(chatId, request.link(), request.tags());
        return ResponseEntity.ok(mapper.toResponse(domain));
    }

    @DeleteMapping
    @Operation(summary = "Удалить ссылку из отслеживания")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "Ссылка успешно удалена"),
                @ApiResponse(responseCode = "400", description = "Некорректный запрос"),
                @ApiResponse(responseCode = "404", description = "Чат не найден или ссылка не отслеживается")
            })
    public ResponseEntity<LinkResponse> deleteLink(
            @RequestHeader("Tg-Chat-Id") Long chatId, @Valid @RequestBody RemoveLinkRequest request) {
        linkService.removeLink(chatId, request.link());
        return ResponseEntity.ok(new LinkResponse(null, request.link(), null, List.of()));
    }

    private ResponseEntity<ApiErrorResponse> rateLimitFallback(Throwable t) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
    }
}

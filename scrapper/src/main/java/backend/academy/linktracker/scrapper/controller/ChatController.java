package backend.academy.linktracker.scrapper.controller;

import backend.academy.linktracker.scrapper.dto.response.ApiErrorResponse;
import backend.academy.linktracker.scrapper.service.ChatService;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tg-chat")
public class ChatController {
    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/{id}")
    @Operation(summary = "Зарегистрировать чат")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "Чат зарегистрирован"),
                @ApiResponse(responseCode = "400", description = "Некорректный ID"),
                @ApiResponse(responseCode = "409", description = "Чат уже существует")
            })
    @RateLimiter(name = "apiRateLimiter", fallbackMethod = "rateLimitFallback")
    public ResponseEntity<Void> registerChat(@PathVariable Long id) {
        chatService.register(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить чат")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "Чат успешно удалён"),
                @ApiResponse(responseCode = "404", description = "Чат не найден")
            })
    public ResponseEntity<Void> deleteChat(@PathVariable Long id) {
        chatService.delete(id);
        return ResponseEntity.ok().build();
    }

    private ResponseEntity<ApiErrorResponse> rateLimitFallback(Throwable t) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
    }
}

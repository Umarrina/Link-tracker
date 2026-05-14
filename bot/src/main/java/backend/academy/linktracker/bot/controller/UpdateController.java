package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.dto.LinkUpdateService;
import backend.academy.linktracker.bot.service.UpdateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UpdateController {
    private static final Logger log = LoggerFactory.getLogger(UpdateController.class);
    private final UpdateService updateService;

    public UpdateController(UpdateService updateService) {
        this.updateService = updateService;
    }

    @PostMapping("/updates")
    @Operation(summary = "Получить обновление от scrapper'а")
    @ApiResponses(
            value = {
                @ApiResponse(responseCode = "200", description = "Обновление обработано успешно"),
                @ApiResponse(
                        responseCode = "400",
                        description = "Некорректный запрос (невалидное тело)",
                        content = @Content(schema = @Schema(implementation = String.class))),
                @ApiResponse(responseCode = "500", description = "Внутренняя ошибка при обработке")
            })
    public ResponseEntity<Void> sendUpdate(@Valid @RequestBody LinkUpdate update) {
        MDC.put("updateId", String.valueOf(update.id()));
        MDC.put("url", update.url());
        log.info("Received update from scrapper");

        LinkUpdateService serviceUpdate = new LinkUpdateService(update);

        try {
            updateService.processUpdate(serviceUpdate);
        } finally {
            MDC.clear();
        }

        return ResponseEntity.ok().build();
    }
}

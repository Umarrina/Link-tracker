package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.service.MessageSender;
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
    private final MessageSender messageSender;

    public UpdateController(MessageSender messageSender) {
        this.messageSender = messageSender;
    }

    @PostMapping("/updates")
    public ResponseEntity<Void> sendUpdate(@Valid @RequestBody LinkUpdate update) {
        MDC.put("updateId", String.valueOf(update.id()));
        MDC.put("url", update.url());
        log.info("Received update from scrapper");

        for (Long chatId : update.tgChatIds()) {
            String text = String.format("Обновление по ссылке %s:\n%s", update.url(), update.description());
            messageSender.send(chatId, text);
        }

        MDC.clear();
        return ResponseEntity.ok().build();
    }
}

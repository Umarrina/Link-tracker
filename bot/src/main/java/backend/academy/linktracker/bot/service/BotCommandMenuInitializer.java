package backend.academy.linktracker.bot.service;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.request.SetMyCommands;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
@Profile("!test")
public class BotCommandMenuInitializer {

    private final TelegramBot telegramBot;

    @EventListener(ApplicationReadyEvent.class)
    public void setCommands() {
        BotCommand[] commands = {
            new BotCommand("/start", "Начать работу"), new BotCommand("/help", "Показать список команд")
        };
        var response = telegramBot.execute(new SetMyCommands(commands));
        MDC.put("event", "menu_update");
        if (response.isOk()) {
            MDC.put("status", "success");
            log.info("Bot commands menu updated successfully");
        } else {
            MDC.put("status", "failed");
            MDC.put("error", response.description());
            log.error("Failed to update bot commands menu");
        }
        MDC.clear();
    }
}

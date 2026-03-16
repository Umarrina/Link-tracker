package backend.academy.linktracker.bot.listener;

import backend.academy.linktracker.bot.service.CommandHandler;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
// из-за других таймингов на платформе слушатель запускается рано и делает лишние запросы, что влияет на тесты
public class TelegramUpdateListener {

    private static final Logger log = LoggerFactory.getLogger(TelegramUpdateListener.class);
    private final TelegramBot bot;
    private final CommandHandler commandHandler;

    public TelegramUpdateListener(TelegramBot bot, CommandHandler commandHandler) {
        this.bot = bot;
        this.commandHandler = commandHandler;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void start() {
        bot.setUpdatesListener(updates -> {
            for (Update update : updates) {
                if (update.message() != null && update.message().text() != null) {
                    commandHandler.handle(
                            update.message().chat().id(), update.message().text());
                }
            }
            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        });

        MDC.put("event", "listener_started");
        log.info("Telegram update listener started");
        MDC.remove("event");
    }
}

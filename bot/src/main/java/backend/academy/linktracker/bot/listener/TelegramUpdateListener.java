package backend.academy.linktracker.bot.listener;

import backend.academy.linktracker.bot.service.CommandHandler;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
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
                    Long chatId = update.message().chat().id();
                    String text = update.message().text();
                    commandHandler.handle(chatId, text);
                }
            }
            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        });
        MDC.put("event", "listener_started");
        log.info("Telegram update listener started");
        MDC.remove("event");
    }
}

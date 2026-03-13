package backend.academy.linktracker.bot.listener;

import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.service.CommandDispatcher;
import backend.academy.linktracker.bot.service.MessageSender;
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
    private final CommandDispatcher dispatcher;
    private final MessageSender messageSender;

    public TelegramUpdateListener(TelegramBot bot, CommandDispatcher dispatcher, MessageSender messageSender) {
        this.bot = bot;
        this.dispatcher = dispatcher;
        this.messageSender = messageSender;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void start() {
        bot.setUpdatesListener(updates -> {
            for (Update update : updates) {
                if (update.message() != null && update.message().text() != null) {
                    handleMessage(update);
                }
            }
            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        });

        MDC.put("event", "listener_started");
        log.info("Telegram update listener started");
        MDC.remove("event");
    }

    public void handleMessage(Update update) {
        Long chatId = update.message().chat().id();
        String command = update.message().text();

        try {
            MDC.put("chatId", String.valueOf(chatId));
            MDC.put("command", command);
            log.info("Received message");

            CommandResult response = dispatcher.dispatch(command, chatId);
            messageSender.send(chatId, response.getText());

            MDC.put("response", response.getText());
            log.info("Sent response");

        } catch (Exception e) {
            MDC.put("error", e.getMessage());
            log.error("Failed to send message", e);
            messageSender.send(chatId, "Произошла внутренняя ошибка. Попробуйте позже.");
        } finally {
            MDC.clear();
        }
    }
}

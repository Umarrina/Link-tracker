package backend.academy.linktracker.bot.listener;

import backend.academy.linktracker.bot.service.CommandDispatcher;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TelegramUpdateListener {

    private final TelegramBot bot;
    private final CommandDispatcher dispatcher;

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

            String response = dispatcher.dispatch(command);

            MDC.put("response", response);
            log.info("Sent response");

            bot.execute(new SendMessage(chatId, response));
        } catch (Exception e) {
            MDC.put("error", e.getMessage());
            log.error("Failed to send message", e);
        } finally {
            MDC.clear();
        }
    }
}

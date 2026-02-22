package backend.academy.linktracker.bot.listener;

import backend.academy.linktracker.bot.service.CommandDispatcher;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TelegramUpdateListener {

    private final TelegramBot bot;
    private final CommandDispatcher dispatcher;

    @PostConstruct
    public void init() {
        bot.setUpdatesListener(updates -> {
            for (Update update : updates) {
                if  (update.message() != null && update.message().text() != null) {
                    handleMessage(update);
                }
            }
            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        });
    }

    public void handleMessage(Update update) {
        Long chatId = update.message().chat().id();
        String message = update.message().text();

        log.info("Received message: chatId={}, command={}", chatId, message);

        String response = dispatcher.dispatch(message);

        log.info("Sent response: chatId={}, response={}", chatId, response);

        try {
            bot.execute(new SendMessage(chatId, response));
        } catch (Exception e) {
            log.error("Failed to send message to chatId={}", chatId, e);
        }
    }
}

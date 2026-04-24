package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import java.util.Locale;
import backend.academy.linktracker.bot.dto.LinkUpdateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

@Service
public class UpdateService {
    private static final Logger log = LoggerFactory.getLogger(UpdateService.class);
    private final MessageSender messageSender;
    private final MessageSource messageSource;

    public UpdateService(MessageSender messageSender, MessageSource messageSource) {
        this.messageSender = messageSender;
        this.messageSource = messageSource;
    }

    public void processUpdate(LinkUpdateService update) {
        String text = messageSource.getMessage(
                "update.message.template", new Object[] {update.url(), update.description()}, Locale.getDefault());

        for (Long chatId : update.tgChatIds()) {
            try {
                messageSender.send(chatId, text);
            } catch (Exception e) {
                log.error("Failed to send update to chat {}", chatId, e);
            }
        }
    }
}

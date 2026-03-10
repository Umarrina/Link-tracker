package backend.academy.linktracker.bot.service;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.request.SetMyCommands;
import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class BotCommandMenuInitializer {

    private final Logger log = LoggerFactory.getLogger(BotCommandMenuInitializer.class);
    private final TelegramBot telegramBot;
    private final CommandDispatcher commandDispatcher;
    private final MessageSource messageSource;

    public BotCommandMenuInitializer(
            TelegramBot telegramBot, CommandDispatcher dispatcher, MessageSource messageSource) {
        this.telegramBot = telegramBot;
        this.commandDispatcher = dispatcher;
        this.messageSource = messageSource;
    }

    @PostConstruct
    public void setCommands() {
        List<BotCommand> botCommands = new ArrayList<>();
        commandDispatcher.getAllCommands().forEach((cmdStr, cmd) -> {
            String description = cmd.getDescription();
            botCommands.add(new BotCommand(cmdStr, description));
        });
        var response = telegramBot.execute(new SetMyCommands(botCommands.toArray(new BotCommand[0])));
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

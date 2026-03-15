package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.command.model.CommandResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

@Component
public class CommandHandler {

    private static final Logger log = LoggerFactory.getLogger(CommandHandler.class);
    private final CommandDispatcher dispatcher;
    private final MessageSender messageSender;

    public CommandHandler(CommandDispatcher dispatcher, MessageSender messageSender) {
        this.dispatcher = dispatcher;
        this.messageSender = messageSender;
    }

    public void handle(Long chatId, String text) {
        try {
            MDC.put("chatId", String.valueOf(chatId));
            MDC.put("command", text);
            log.info("Received message");

            CommandResult result = dispatcher.dispatch(text, chatId);
            messageSender.send(chatId, result.getText());

            MDC.put("response", result.getText());
            log.info("Sent response");
        } catch (Exception e) {
            MDC.put("error", e.getMessage());
            log.error("Failed to process message", e);
        } finally {
            MDC.clear();
        }
    }
}

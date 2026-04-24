package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.command.model.Command;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

@Service
public class CommandDispatcher {
    private static final Logger log = LoggerFactory.getLogger(CommandDispatcher.class);
    private final Map<String, Command> commands = new HashMap<>();
    private final MessageSource messageSource;

    public CommandDispatcher(List<Command> commandList, MessageSource messageSource) {
        for (Command cmd : commandList) {
            commands.put(cmd.getCommand(), cmd);
        }
        this.messageSource = messageSource;
    }

    public CommandResult dispatch(String commandText, Long chatId) {
        MDC.put("command", commandText);
        try {
            Command command = commands.get(commandText);
            if (command != null) {
                MDC.put("status", "found");
                log.info("Dispatching command");
                CommandContext ctx = new CommandContext(chatId, commandText);
                return command.execute(ctx);
            } else {
                MDC.put("status", "not_found");
                log.warn("Unknown command received");
                String unknownMessage =
                        messageSource.getMessage("command.unknown", null, java.util.Locale.getDefault());
                return new TextCommandResult(unknownMessage);
            }
        } finally {
            MDC.remove("status");
            MDC.remove("command");
        }
    }

    private String getMessage(String code) {
        return messageSource.getMessage(code, null, Locale.getDefault());
    }

    public Map<String, Command> getAllCommands() {
        return commands;
    }
}

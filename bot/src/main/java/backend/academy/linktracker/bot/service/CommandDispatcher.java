package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.command.model.Command;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.bot.state.UserStateStorage;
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
    private final UserStateStorage userStateStorage;
    private final DialogProcessor dialogProcessor;

    public CommandDispatcher(List<Command> commandList, MessageSource messageSource,  UserStateStorage userStateStorage, DialogProcessor dialogProcessor) {
        for (Command cmd : commandList) {
            commands.put(cmd.getCommand(), cmd);
        }
        this.messageSource = messageSource;
        this.userStateStorage = userStateStorage;
        this.dialogProcessor = dialogProcessor;
    }

    public CommandResult dispatch(String commandText, Long chatId) {
        MDC.put("command", commandText);
        MDC.put("chatId", chatId.toString());
        try {
            if ("/cancel".equals(commandText)) {
                userStateStorage.setState(chatId, UserState.NONE);
                Command cancel = commands.get("/cancel");
                if (cancel != null) {
                    return cancel.execute(new CommandContext(chatId, commandText));
                }
            }

            UserState state = userStateStorage.getState(chatId);
            if (state != UserState.NONE) {
                return handleDialogState(commandText, chatId, state);
            }

            return executeCommand(commandText, chatId);
        } finally {
            MDC.clear();
        }
    }

    private CommandResult handleDialogState(String commandText, Long chatId, UserState state) {
        if (commandText.startsWith("/")) {
            userStateStorage.setState(chatId, UserState.NONE);
            return executeCommand(commandText, chatId);
        } else {
            CommandResult result = dialogProcessor.process(chatId, commandText);
            if (result != null) {
                return result;
            }
            userStateStorage.setState(chatId, UserState.NONE);
            return new TextCommandResult(getMessage("command.error"));
        }
    }

    private CommandResult executeCommand(String commandText, Long chatId) {
        Command command = commands.get(commandText);
        if (command != null) {
            MDC.put("status", "found");
            log.info("Dispatching command");
            return command.execute(new CommandContext(chatId, commandText));
        }
        MDC.put("status", "not_found");
        log.warn("Unknown command received");
        return new TextCommandResult(getMessage("command.unknown"));
    }

    private String getMessage(String code) {
        return messageSource.getMessage(code, null, Locale.getDefault());
    }

    public Map<String, Command> getAllCommands() {
        return commands;
    }
}

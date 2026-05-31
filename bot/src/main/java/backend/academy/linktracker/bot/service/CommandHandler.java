package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.bot.state.UserStateStorage;
import backend.academy.linktracker.bot.util.GetMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

@Component
public class CommandHandler {
    private static final Logger log = LoggerFactory.getLogger(CommandHandler.class);
    private final ChatRegistrationService registrationService;
    private final CommandDispatcher commandDispatcher;
    private final DialogProcessor dialogProcessor;
    private final MessageSender messageSender;
    private final UserStateStorage userStateStorage;
    private final GetMessage getMessage;
    private final RateLimiter rateLimiter;

    public CommandHandler(
            ChatRegistrationService registrationService,
            CommandDispatcher commandDispatcher,
            DialogProcessor dialogProcessor,
            MessageSender messageSender,
            UserStateStorage userStateStorage,
            GetMessage getMessage,
            RateLimiter rateLimiter) {
        this.registrationService = registrationService;
        this.commandDispatcher = commandDispatcher;
        this.dialogProcessor = dialogProcessor;
        this.messageSender = messageSender;
        this.userStateStorage = userStateStorage;
        this.getMessage = getMessage;
        this.rateLimiter = rateLimiter;
    }

    public void handle(Long chatId, String message) {
        MDC.put("chatId", chatId.toString());
        MDC.put("message", message);
        try {
            if (!rateLimiter.tryAcquire(chatId)) {
                messageSender.send(chatId, getMessage.execute("command.rate_limit"));
                return;
            }

            registrationService.ensureRegistered(chatId);
            CommandResult result = processMessage(chatId, message);
            messageSender.send(chatId, result.getText());
        } catch (Exception e) {
            log.error("Error handling message", e);
            messageSender.send(chatId, getMessage.execute("command.internal_error"));
        } finally {
            MDC.clear();
        }
    }

    private CommandResult processMessage(Long chatId, String message) {
        UserState state = userStateStorage.getState(chatId);
        if (state != UserState.NONE) {
            if (message.startsWith("/") && !"/skip".equals(message)) {
                if ("/cancel".equals(message)) {
                    return commandDispatcher.dispatch(message, chatId);
                }
                return new TextCommandResult(getMessage.execute("command.dialog.in_progress"));
            }
            CommandResult result = dialogProcessor.process(chatId, message);
            if (result != null) {
                return result;
            }
            userStateStorage.setState(chatId, UserState.NONE);
            return commandDispatcher.dispatch(message, chatId);
        }
        return commandDispatcher.dispatch(message, chatId);
    }
}

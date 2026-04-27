package backend.academy.linktracker.bot.processState;

import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.bot.state.UserStateStorage;
import backend.academy.linktracker.bot.util.GetMessage;
import backend.academy.linktracker.bot.util.IsValidUrl;
import org.springframework.stereotype.Component;

@Component
public class WaitingLinkHandler {
    private final UserStateStorage userStateStorage;
    private final GetMessage getMessage;

    public WaitingLinkHandler(UserStateStorage userStateStorage, GetMessage getMessage) {
        this.userStateStorage = userStateStorage;
        this.getMessage = getMessage;
    }

    public CommandResult execute(Long chatId, String message) {
        if (!IsValidUrl.isValidUrl(message)) {
            return new TextCommandResult(getMessage.getMessage("command.track.error.invalid_link"));
        }
        userStateStorage.setPendingLink(chatId, message);
        userStateStorage.setState(chatId, UserState.WAITING_TAG);
        return new TextCommandResult(getMessage.getMessage("command.track.prompt.tags"));
    }
}

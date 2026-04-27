package backend.academy.linktracker.bot.processState;

import static backend.academy.linktracker.bot.util.GetMessage.getMessage;
import static backend.academy.linktracker.bot.util.IsValidUrl.isValidUrl;

import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.bot.state.UserStateStorage;
import org.springframework.stereotype.Component;

@Component
public class WaitingLinkHandler {

    public static CommandResult execute(Long chatId, String message, UserStateStorage userStateStorage) {
        if (!isValidUrl(message)) {
            return new TextCommandResult(getMessage("command.track.error.invalid_link"));
        }
        userStateStorage.setPendingLink(chatId, message);
        userStateStorage.setState(chatId, UserState.WAITING_TAG);
        return new TextCommandResult(getMessage("command.track.prompt.tags"));
    }
}

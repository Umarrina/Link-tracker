package backend.academy.linktracker.bot.processState;

import static backend.academy.linktracker.bot.util.GetMessage.getMessage;
import static backend.academy.linktracker.bot.util.IsValidUrl.isValidUrl;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.bot.state.UserStateStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WaitingUntrackLinkHandler {
    private static final Logger log = LoggerFactory.getLogger(WaitingUntrackLinkHandler.class);

    public static CommandResult execute(
            Long chatId, String message, UserStateStorage userStateStorage, ScrapperClient scrapperClient) {
        if (!isValidUrl(message)) {
            return new TextCommandResult(getMessage("command.untrack.error.invalid_link"));
        }
        try {
            scrapperClient.removeLink(chatId, message);
            userStateStorage.setState(chatId, UserState.NONE);
            return new TextCommandResult(getMessage("command.untrack.success"));
        } catch (Exception e) {
            log.error("Error removing link", e);
            return new TextCommandResult(getMessage("command.untrack.error.generic", e.getMessage()));
        }
    }
}

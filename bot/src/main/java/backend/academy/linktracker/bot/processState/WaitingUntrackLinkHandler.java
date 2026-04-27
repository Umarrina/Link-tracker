package backend.academy.linktracker.bot.processState;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.bot.state.UserStateStorage;
import backend.academy.linktracker.bot.util.GetMessage;
import backend.academy.linktracker.bot.util.IsValidUrl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class WaitingUntrackLinkHandler {
    private static final Logger log = LoggerFactory.getLogger(WaitingUntrackLinkHandler.class);
    private final UserStateStorage userStateStorage;
    private final ScrapperClient scrapperClient;
    private final GetMessage getMessage;

    public WaitingUntrackLinkHandler(
            UserStateStorage userStateStorage, ScrapperClient scrapperClient, GetMessage getMessage) {
        this.userStateStorage = userStateStorage;
        this.scrapperClient = scrapperClient;
        this.getMessage = getMessage;
    }

    public CommandResult execute(Long chatId, String message) {
        if (!IsValidUrl.isValidUrl(message)) {
            return new TextCommandResult(getMessage.execute("command.untrack.error.invalid_link"));
        }
        try {
            scrapperClient.removeLink(chatId, message);
            userStateStorage.setState(chatId, UserState.NONE);
            return new TextCommandResult(getMessage.execute("command.untrack.success"));
        } catch (Exception e) {
            log.error("Error removing link", e);
            return new TextCommandResult(getMessage.execute("command.untrack.error.generic", e.getMessage()));
        }
    }
}

package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.processState.WaitingLinkHandler;
import backend.academy.linktracker.bot.processState.WaitingTagHandler;
import backend.academy.linktracker.bot.processState.WaitingUntrackLinkHandler;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.bot.state.UserStateStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class DialogProcessor {
    private static final Logger log = LoggerFactory.getLogger(DialogProcessor.class);
    private final UserStateStorage userStateStorage;
    private final ScrapperClient scrapperClient;

    public DialogProcessor(
            UserStateStorage userStateStorage, ScrapperClient scrapperClient) {
        this.userStateStorage = userStateStorage;
        this.scrapperClient = scrapperClient;
    }

    public CommandResult process(Long chatId, String message) {
        UserState userState = userStateStorage.getState(chatId);
        if (userState == null || userState == UserState.NONE) {
            return null;
        }

        switch (userState) {
            case WAITING_LINK:
                return WaitingLinkHandler.execute(chatId, message, userStateStorage);
            case WAITING_TAG:
                return WaitingTagHandler.execute(chatId, message, userStateStorage, scrapperClient);
            case WAITING_UNTRACK_LINK:
                return WaitingUntrackLinkHandler.execute(chatId, message, userStateStorage, scrapperClient);
            default:
                userStateStorage.setState(chatId, UserState.NONE);
                return new TextCommandResult("Неизвестное состояние. Отмена.");
        }
    }
}

package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.processState.WaitingLinkHandler;
import backend.academy.linktracker.bot.processState.WaitingTagHandler;
import backend.academy.linktracker.bot.processState.WaitingUntrackLinkHandler;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.bot.state.UserStateStorage;
import org.springframework.stereotype.Component;

@Component
public class DialogProcessor {
    private final UserStateStorage userStateStorage;
    private final WaitingLinkHandler waitingLinkHandler;
    private final WaitingTagHandler waitingTagHandler;
    private final WaitingUntrackLinkHandler waitingUntrackLinkHandler;

    public DialogProcessor(UserStateStorage userStateStorage,
                           WaitingLinkHandler waitingLinkHandler,
                           WaitingTagHandler waitingTagHandler,
                           WaitingUntrackLinkHandler waitingUntrackLinkHandler) {
        this.userStateStorage = userStateStorage;
        this.waitingLinkHandler = waitingLinkHandler;
        this.waitingTagHandler = waitingTagHandler;
        this.waitingUntrackLinkHandler = waitingUntrackLinkHandler;
    }

    public CommandResult process(Long chatId, String message) {
        UserState userState = userStateStorage.getState(chatId);
        if (userState == null || userState == UserState.NONE) {
            return null;
        }

        switch (userState) {
            case WAITING_LINK:
                return waitingLinkHandler.execute(chatId, message);
            case WAITING_TAG:
                return waitingTagHandler.execute(chatId, message);
            case WAITING_UNTRACK_LINK:
                return waitingUntrackLinkHandler.execute(chatId, message);
            default:
                userStateStorage.setState(chatId, UserState.NONE);
                return new TextCommandResult("Неизвестное состояние. Отмена.");
        }
    }
}

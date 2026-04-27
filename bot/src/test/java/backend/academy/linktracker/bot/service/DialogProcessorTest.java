package backend.academy.linktracker.bot.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.BaseBotUnitTest;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.processState.WaitingLinkHandler;
import backend.academy.linktracker.bot.processState.WaitingTagHandler;
import backend.academy.linktracker.bot.processState.WaitingUntrackLinkHandler;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.bot.state.UserStateStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DialogProcessorTest extends BaseBotUnitTest {

    private UserStateStorage userStateStorage;
    private WaitingLinkHandler waitingLinkHandler;
    private WaitingTagHandler waitingTagHandler;
    private WaitingUntrackLinkHandler waitingUntrackLinkHandler;
    private DialogProcessor dialogProcessor;
    private final Long chatId = 123L;

    @BeforeEach
    void setUp() {
        // ARRANGE
        userStateStorage = mock(UserStateStorage.class);
        waitingLinkHandler = mock(WaitingLinkHandler.class);
        waitingTagHandler = mock(WaitingTagHandler.class);
        waitingUntrackLinkHandler = mock(WaitingUntrackLinkHandler.class);
        dialogProcessor =
                new DialogProcessor(userStateStorage, waitingLinkHandler, waitingTagHandler, waitingUntrackLinkHandler);
    }

    @Test
    void process_shouldReturnNullIfStateIsNone() {
        // ARRANGE
        when(userStateStorage.getState(chatId)).thenReturn(UserState.NONE);
        // ACT
        CommandResult result = dialogProcessor.process(chatId, "any");
        // ASSERT
        assertThat(result).isNull();
    }

    @Test
    void process_shouldCallWaitingLinkHandler() {
        // ARRANGE
        when(userStateStorage.getState(chatId)).thenReturn(UserState.WAITING_LINK);
        when(waitingLinkHandler.execute(chatId, "link")).thenReturn(new TextCommandResult("link result"));
        // ACT
        CommandResult result = dialogProcessor.process(chatId, "link");
        // ASSERT
        verify(waitingLinkHandler).execute(chatId, "link");
        assertThat(result.getText()).isEqualTo("link result");
    }

    @Test
    void process_shouldCallWaitingTagHandler() {
        // ARRANGE
        when(userStateStorage.getState(chatId)).thenReturn(UserState.WAITING_TAG);
        when(waitingTagHandler.execute(chatId, "tag")).thenReturn(new TextCommandResult("tag result"));
        // ACT
        CommandResult result = dialogProcessor.process(chatId, "tag");
        // ASSERT
        verify(waitingTagHandler).execute(chatId, "tag");
        assertThat(result.getText()).isEqualTo("tag result");
    }

    @Test
    void process_shouldCallWaitingUntrackLinkHandler() {
        // ARRANGE
        when(userStateStorage.getState(chatId)).thenReturn(UserState.WAITING_UNTRACK_LINK);
        when(waitingUntrackLinkHandler.execute(chatId, "untrack")).thenReturn(new TextCommandResult("untrack result"));
        // ACT
        CommandResult result = dialogProcessor.process(chatId, "untrack");
        // ASSERT
        verify(waitingUntrackLinkHandler).execute(chatId, "untrack");
        assertThat(result.getText()).isEqualTo("untrack result");
    }
}

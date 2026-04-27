package backend.academy.linktracker.bot.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.BaseBotUnitTest;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.bot.state.UserStateStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UntrackCommandTest extends BaseBotUnitTest {

    private UserStateStorage userStateStorage;
    private UntrackCommand command;

    @BeforeEach
    void setUp() {
        // ARRANGE
        userStateStorage = mock(UserStateStorage.class);
        command = new UntrackCommand(messageSource, getMessage, userStateStorage);
    }

    @Test
    void shouldSetWaitingUntrackLinkStateAndReturnPrompt() {
        // ARRANGE
        CommandContext ctx = new CommandContext(123L, "/untrack");
        // ACT
        CommandResult result = command.execute(ctx);
        // ASSERT
        assertThat(result.getText()).isEqualTo("command.untrack.prompt.link");
        verify(userStateStorage).setState(123L, UserState.WAITING_UNTRACK_LINK);
    }

    @Test
    void shouldReturnCorrectCommandAndDescription() {
        // ACT
        String cmd = command.getCommand();
        String desc = command.getDescription();
        // ASSERT
        assertThat(cmd).isEqualTo("/untrack");
        assertThat(desc).isEqualTo("command.untrack.description");
    }
}

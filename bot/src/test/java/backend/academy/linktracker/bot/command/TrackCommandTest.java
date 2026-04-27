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

class TrackCommandTest extends BaseBotUnitTest {

    private UserStateStorage userStateStorage;
    private TrackCommand command;

    @BeforeEach
    void setUp() {
        // ARRANGE
        userStateStorage = mock(UserStateStorage.class);
        command = new TrackCommand(messageSource, getMessage, userStateStorage);
    }

    @Test
    void shouldSetWaitingLinkStateAndReturnPrompt() {
        // ARRANGE
        CommandContext ctx = new CommandContext(123L, "/track");
        // ACT
        CommandResult result = command.execute(ctx);
        // ASSERT
        assertThat(result.getText()).isEqualTo("command.track.prompt.link");
        verify(userStateStorage).setState(123L, UserState.WAITING_LINK);
    }

    @Test
    void shouldReturnCorrectCommandAndDescription() {
        // ACT
        String cmd = command.getCommand();
        String desc = command.getDescription();
        // ASSERT
        assertThat(cmd).isEqualTo("/track");
        assertThat(desc).isEqualTo("command.track.description");
    }
}

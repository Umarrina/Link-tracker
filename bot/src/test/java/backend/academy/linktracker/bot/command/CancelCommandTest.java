package backend.academy.linktracker.bot.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.BaseBotUnitTest;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.state.UserStateStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CancelCommandTest extends BaseBotUnitTest {

    private UserStateStorage userStateStorage;
    private CancelCommand command;

    @BeforeEach
    void setUp() {
        // ARRANGE
        userStateStorage = mock(UserStateStorage.class);
        command = new CancelCommand(messageSource, getMessage, userStateStorage);
    }

    @Test
    void shouldResetStateAndReturnCancelMessage() {
        // ARRANGE
        CommandContext ctx = new CommandContext(123L, "/cancel");
        // ACT
        CommandResult result = command.execute(ctx);
        // ASSERT
        assertThat(result.getText()).isEqualTo("command.cancel.message");
        verify(userStateStorage).setState(123L, null);
    }

    @Test
    void shouldReturnCorrectCommandAndDescription() {
        // ACT
        String actualCommand = command.getCommand();
        String actualDescription = command.getDescription();
        // ASSERT
        assertThat(actualCommand).isEqualTo("/cancel");
        assertThat(actualDescription).isEqualTo("command.cancel.description");
    }
}

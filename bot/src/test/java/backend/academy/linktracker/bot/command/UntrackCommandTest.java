package backend.academy.linktracker.bot.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.bot.state.UserStateStorage;
import java.util.Locale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;

class UntrackCommandTest {

    private MessageSource messageSource;
    private UserStateStorage userStateStorage;
    private UntrackCommand command;

    @BeforeEach
    void setUp() {
        // ARRANGE
        messageSource = mock(MessageSource.class);
        when(messageSource.getMessage(eq("command.untrack.prompt.link"), any(), any(Locale.class)))
            .thenReturn("Введите ссылку для удаления");
        when(messageSource.getMessage(eq("command.untrack.description"), any(), any(Locale.class)))
            .thenReturn("Прекратить отслеживание");

        userStateStorage = mock(UserStateStorage.class);
        command = new UntrackCommand(messageSource, userStateStorage);
    }

    @Test
    void shouldSetWaitingUntrackLinkStateAndReturnPrompt() {
        // ARRANGE
        CommandContext ctx = new CommandContext(123L, "/untrack");

        // ACT
        CommandResult result = command.execute(ctx);

        // ASSERT
        assertThat(result.getText()).isEqualTo("Введите ссылку для удаления");
        verify(userStateStorage).setState(123L, UserState.WAITING_UNTRACK_LINK);
    }

    @Test
    void shouldReturnCorrectCommandAndDescription() {
        // ACT
        String cmd = command.getCommand();
        String desc = command.getDescription();

        // ASSERT
        assertThat(cmd).isEqualTo("/untrack");
        assertThat(desc).isEqualTo("Прекратить отслеживание");
    }
}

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
        CommandResult result = command.execute(new CommandContext(123L, "/untrack"));

        assertThat(result.getText()).isEqualTo("Введите ссылку для удаления");
        verify(userStateStorage).setState(123L, UserState.WAITING_UNTRACK_LINK);
    }

    @Test
    void shouldReturnCorrectCommandAndDescription() {
        assertThat(command.getCommand()).isEqualTo("/untrack");
        assertThat(command.getDescription()).isEqualTo("Прекратить отслеживание");
    }
}

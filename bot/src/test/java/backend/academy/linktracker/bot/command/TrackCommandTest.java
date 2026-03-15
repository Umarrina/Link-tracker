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

class TrackCommandTest {

    private MessageSource messageSource;
    private UserStateStorage userStateStorage;
    private TrackCommand command;

    @BeforeEach
    void setUp() {
        messageSource = mock(MessageSource.class);
        when(messageSource.getMessage(eq("command.track.prompt.link"), any(), any(Locale.class)))
                .thenReturn("Введите ссылку");
        when(messageSource.getMessage(eq("command.track.description"), any(), any(Locale.class)))
                .thenReturn("Начать отслеживание");

        userStateStorage = mock(UserStateStorage.class);
        command = new TrackCommand(messageSource, userStateStorage);
    }

    @Test
    void shouldSetWaitingLinkStateAndReturnPrompt() {
        CommandResult result = command.execute(new CommandContext(123L, "/track"));

        assertThat(result.getText()).isEqualTo("Введите ссылку");
        verify(userStateStorage).setState(123L, UserState.WAITING_LINK);
    }

    @Test
    void shouldReturnCorrectCommandAndDescription() {
        assertThat(command.getCommand()).isEqualTo("/track");
        assertThat(command.getDescription()).isEqualTo("Начать отслеживание");
    }
}

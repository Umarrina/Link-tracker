package backend.academy.linktracker.bot.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.state.UserStateStorage;
import java.util.Locale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;

class CancelCommandTest {

    private MessageSource messageSource;
    private UserStateStorage userStateStorage;
    private CancelCommand command;

    @BeforeEach
    void setUp() {
        // ARRANGE
        messageSource = mock(MessageSource.class);
        when(messageSource.getMessage(eq("command.cancel.message"), any(), any(Locale.class)))
                .thenReturn("Операция отменена");
        when(messageSource.getMessage(eq("command.cancel.description"), any(), any(Locale.class)))
                .thenReturn("Отмена");

        userStateStorage = mock(UserStateStorage.class);
        command = new CancelCommand(messageSource, userStateStorage);
    }

    @Test
    void shouldResetStateAndReturnCancelMessage() {
        // ARRANGE
        CommandContext commandContext = new CommandContext(123L, "/cancel");

        // ACT
        CommandResult result = command.execute(commandContext);

        // ASSERT
        assertThat(result.getText()).isEqualTo("Операция отменена");
        verify(userStateStorage).setState(123L, null);
    }

    @Test
    void shouldReturnCorrectCommandAndDescription() {
        // ACT
        String actualCommand = command.getCommand();
        String actualDescription = command.getDescription();

        // ASSERT
        assertThat(actualCommand).isEqualTo("/cancel");
        assertThat(actualDescription).isEqualTo("Отмена");
    }
}

package backend.academy.linktracker.bot.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import java.util.Locale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;

class StartCommandTest {

    private MessageSource messageSource;
    private StartCommand command;

    @BeforeEach
    void setUp() {
        messageSource = mock(MessageSource.class);
        when(messageSource.getMessage(eq("command.start.message"), any(), any(Locale.class)))
                .thenReturn("Welcome!");
        when(messageSource.getMessage(eq("command.start.description"), any(), any(Locale.class)))
                .thenReturn("Start description");

        command = new StartCommand(messageSource);
    }

    @Test
    void shouldReturnWelcomeMessage() {
        CommandResult result = command.execute(new CommandContext(123L, "/start"));
        assertThat(result.getText()).isEqualTo("Welcome!");
    }

    @Test
    void shouldReturnCorrectCommandAndDescription() {
        assertThat(command.getCommand()).isEqualTo("/start");
        assertThat(command.getDescription()).isEqualTo("Start description");
    }
}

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
        // ARRANGE
        messageSource = mock(MessageSource.class);
        when(messageSource.getMessage(eq("command.start.message"), any(), any(Locale.class)))
                .thenReturn("Welcome!");
        when(messageSource.getMessage(eq("command.start.description"), any(), any(Locale.class)))
                .thenReturn("Start description");

        command = new StartCommand(messageSource);
    }

    @Test
    void shouldReturnWelcomeMessage() {
        // ACT
        CommandResult result = command.execute(new CommandContext(123L, "/start"));

        // ASSERT
        assertThat(result.getText()).isEqualTo("Welcome!");
    }

    @Test
    void shouldReturnCorrectCommandAndDescription() {
        // ACT
        String actualCommand = command.getCommand();
        String actualDescription = command.getDescription();

        // ASSERT
        assertThat(actualCommand).isEqualTo("/start");
        assertThat(actualDescription).isEqualTo("Start description");
    }
}

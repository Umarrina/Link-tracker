package backend.academy.linktracker.bot.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.command.model.Command;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;

class HelpCommandTest {

    private MessageSource messageSource;
    private HelpCommand helpCommand;
    private Command mockCmd1;
    private Command mockCmd2;
    private Command mockHelp;

    @BeforeEach
    void setUp() {
        // ARRANGE
        messageSource = mock(MessageSource.class);
        when(messageSource.getMessage(eq("command.help.message"), any(), any(Locale.class)))
                .thenReturn("Справка:");
        when(messageSource.getMessage(eq("command.help.description"), any(), any(Locale.class)))
                .thenReturn("Показать помощь");

        mockCmd1 = mock(Command.class);
        when(mockCmd1.getCommand()).thenReturn("/cmd1");
        when(mockCmd1.getDescription()).thenReturn("Команда 1");

        mockCmd2 = mock(Command.class);
        when(mockCmd2.getCommand()).thenReturn("/cmd2");
        when(mockCmd2.getDescription()).thenReturn("Команда 2");

        mockHelp = mock(Command.class);
        when(mockHelp.getCommand()).thenReturn("/help");
        when(mockHelp.getDescription()).thenReturn("Показать помощь");

        helpCommand = new HelpCommand(messageSource, List.of(mockCmd1, mockCmd2, mockHelp));
    }

    @Test
    void shouldReturnHelpTextWithoutDuplicatingItself() {
        // ARRANGE
        CommandResult result = helpCommand.execute(new CommandContext(123L, "/help"));

        // ACT
        String text = result.getText();

        // ASSERT
        assertThat(text).contains("Справка:");
        assertThat(text).contains("/cmd1 - Команда 1");
        assertThat(text).contains("/cmd2 - Команда 2");
        assertThat(text).contains("/help - Показать помощь");
        assertThat(text).containsOnlyOnce("/help - Показать помощь");
    }

    @Test
    void shouldReturnCorrectCommandAndDescription() {
        // ACT
        String actualCommand = helpCommand.getCommand();
        String actualDescription = helpCommand.getDescription();

        // ASSERT
        assertThat(actualCommand).isEqualTo("/help");
        assertThat(actualDescription).isEqualTo("Показать помощь");
    }
}

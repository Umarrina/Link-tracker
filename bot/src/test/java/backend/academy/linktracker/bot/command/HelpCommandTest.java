package backend.academy.linktracker.bot.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.BaseBotUnitTest;
import backend.academy.linktracker.bot.command.model.Command;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HelpCommandTest extends BaseBotUnitTest {

    private HelpCommand helpCommand;

    @BeforeEach
    void setUp() {
        // ARRANGE – настройка моков для сообщений
        when(messageSource.getMessage(eq("command.help.description"), any(), any(Locale.class)))
                .thenReturn("Показать помощь");
        when(getMessage.execute("command.help.description")).thenReturn("Показать помощь");
        when(getMessage.execute("command.help.message")).thenReturn("command.help.message");

        Command mockCmd1 = mock(Command.class);
        when(mockCmd1.getCommand()).thenReturn("/cmd1");
        when(mockCmd1.getDescription()).thenReturn("Команда 1");

        Command mockCmd2 = mock(Command.class);
        when(mockCmd2.getCommand()).thenReturn("/cmd2");
        when(mockCmd2.getDescription()).thenReturn("Команда 2");

        Command mockHelp = mock(Command.class);
        when(mockHelp.getCommand()).thenReturn("/help");
        when(mockHelp.getDescription()).thenReturn("Показать помощь");

        helpCommand = new HelpCommand(messageSource, getMessage, List.of(mockCmd1, mockCmd2, mockHelp));
    }

    @Test
    void shouldReturnHelpTextWithoutDuplicatingItself() {
        // ARRANGE
        CommandContext ctx = new CommandContext(123L, "/help");
        // ACT
        CommandResult result = helpCommand.execute(ctx);
        String text = result.getText();
        // ASSERT
        assertThat(text).contains("command.help.message");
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

package backend.academy.linktracker.bot.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.BaseBotUnitTest;
import backend.academy.linktracker.bot.command.model.Command;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CommandDispatcherTest extends BaseBotUnitTest {

    private CommandDispatcher dispatcher;
    private Command mockCommand;

    @BeforeEach
    void setUp() {
        // ARRANGE
        mockCommand = mock(Command.class);
        when(mockCommand.getCommand()).thenReturn("/test");
        when(mockCommand.execute(any(CommandContext.class))).thenReturn(new TextCommandResult("test result"));
        dispatcher = new CommandDispatcher(List.of(mockCommand), messageSource);
    }

    @Test
    void shouldFindExactCommand() {
        // ARRANGE
        Long chatId = 123L;
        String commandText = "/test";
        // ACT
        CommandResult result = dispatcher.dispatch(commandText, chatId);
        // ASSERT
        assertThat(result.getText()).isEqualTo("test result");
        verify(mockCommand)
                .execute(argThat(
                        ctx -> ctx.text().equals(commandText) && ctx.chatId().equals(chatId)));
    }

    @Test
    void shouldReturnUnknownForUnknownCommand() {
        // ARRANGE
        Long chatId = 123L;
        String unknownCommand = "/unknown";
        // ACT
        CommandResult result = dispatcher.dispatch(unknownCommand, chatId);
        // ASSERT
        assertThat(result.getText()).isEqualTo("command.unknown");
        verify(mockCommand, never()).execute(any());
    }

    @Test
    void shouldReturnUnknownForCommandWithArguments() {
        // ARRANGE
        Long chatId = 123L;
        String commandWithArg = "/test arg";
        // ACT
        CommandResult result = dispatcher.dispatch(commandWithArg, chatId);
        // ASSERT
        assertThat(result.getText()).isEqualTo("command.unknown");
    }
}

package backend.academy.linktracker.bot.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.command.model.Command;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;

class CommandDispatcherTest {

    private MessageSource messageSource;
    private CommandDispatcher dispatcher;
    private Command mockCommand;

    @BeforeEach
    void setUp() {
        // ARRANGE
        messageSource = mock(MessageSource.class);
        when(messageSource.getMessage(eq("command.unknown"), any(), any(Locale.class)))
            .thenReturn("Неизвестная команда");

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
        assertThat(result.getText()).isEqualTo("Неизвестная команда");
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
        assertThat(result.getText()).isEqualTo("Неизвестная команда");
    }
}

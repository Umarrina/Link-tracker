package backend.academy.linktracker.bot.service;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.bot.state.UserStateStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;

class CommandHandlerTest {

    private ChatRegistrationService registrationService;
    private CommandDispatcher commandDispatcher;
    private DialogProcessor dialogProcessor;
    private MessageSender messageSender;
    private UserStateStorage userStateStorage;
    private CommandHandler handler;

    private final Long chatId = 123L;

    @BeforeEach
    void setUp() {
        // ARRANGE
        registrationService = mock(ChatRegistrationService.class);
        commandDispatcher = mock(CommandDispatcher.class);
        dialogProcessor = mock(DialogProcessor.class);
        messageSender = mock(MessageSender.class);
        userStateStorage = mock(UserStateStorage.class);
        handler = new CommandHandler(
            registrationService,
            commandDispatcher,
            dialogProcessor,
            messageSender,
            userStateStorage);
    }

    @Test
    void handle_shouldRegisterChatAndDispatchCommand() {
        // ARRANGE
        when(commandDispatcher.dispatch("/start", chatId)).thenReturn(new TextCommandResult("ok"));

        // ACT
        handler.handle(chatId, "/start");

        // ASSERT
        verify(registrationService).ensureRegistered(chatId);
        verify(commandDispatcher).dispatch("/start", chatId);
        verify(messageSender).send(chatId, "ok");
    }

    @Test
    void handle_shouldHandleCancel() {
        // ARRANGE
        when(commandDispatcher.dispatch("/cancel", chatId)).thenReturn(new TextCommandResult("cancelled"));

        // ACT
        handler.handle(chatId, "/cancel");

        // ASSERT
        verify(userStateStorage).setState(chatId, UserState.NONE);
        verify(commandDispatcher).dispatch("/cancel", chatId);
        verify(messageSender).send(chatId, "cancelled");
    }

    @Test
    void handle_shouldUseDialogProcessorWhenInState() {
        // ARRANGE
        when(userStateStorage.getState(chatId)).thenReturn(UserState.WAITING_LINK);
        when(dialogProcessor.process(chatId, "input")).thenReturn(new TextCommandResult("dialog"));

        // ACT
        handler.handle(chatId, "input");

        // ASSERT
        verify(dialogProcessor).process(chatId, "input");
        verify(commandDispatcher, never()).dispatch(anyString(), anyLong());
        verify(messageSender).send(chatId, "dialog");
    }

    @Test
    void handle_shouldFallbackToCommandIfDialogReturnsNull() {
        // ARRANGE
        when(userStateStorage.getState(chatId)).thenReturn(UserState.WAITING_LINK);
        when(dialogProcessor.process(chatId, "input")).thenReturn(null);
        when(commandDispatcher.dispatch("input", chatId)).thenReturn(new TextCommandResult("command"));

        // ACT
        handler.handle(chatId, "input");

        // ASSERT
        verify(dialogProcessor).process(chatId, "input");
        verify(userStateStorage).setState(chatId, UserState.NONE);
        verify(commandDispatcher).dispatch("input", chatId);
        verify(messageSender).send(chatId, "command");
    }

    @Test
    void handle_shouldExecuteCommandIfCommandReceivedDuringDialog() {
        // ARRANGE
        when(userStateStorage.getState(chatId)).thenReturn(UserState.WAITING_LINK);
        when(commandDispatcher.dispatch("/list", chatId)).thenReturn(new TextCommandResult("list"));

        // ACT
        handler.handle(chatId, "/list");

        // ASSERT
        verify(userStateStorage).setState(chatId, UserState.NONE);
        verify(commandDispatcher).dispatch("/list", chatId);
        verify(messageSender).send(chatId, "list");
        verify(dialogProcessor, never()).process(anyLong(), anyString());
    }

    @Test
    void handle_shouldSendErrorMessageOnException() {
        // ARRANGE
        doThrow(new RuntimeException("fail")).when(registrationService).ensureRegistered(chatId);

        // ACT
        handler.handle(chatId, "/start");

        // ASSERT
        verify(messageSender).send(eq(chatId), contains("Внутренняя ошибка"));
    }
}

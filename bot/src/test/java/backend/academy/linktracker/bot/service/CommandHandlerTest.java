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
    private MessageSource messageSource;

    private final Long chatId = 123L;

    @BeforeEach
    void setUp() {
        registrationService = mock(ChatRegistrationService.class);
        commandDispatcher = mock(CommandDispatcher.class);
        dialogProcessor = mock(DialogProcessor.class);
        messageSender = mock(MessageSender.class);
        userStateStorage = mock(UserStateStorage.class);
        messageSource = mock(MessageSource.class);
        handler = new CommandHandler(
                registrationService,
                commandDispatcher,
                dialogProcessor,
                messageSender,
                userStateStorage,
                messageSource);
    }

    @Test
    void handle_shouldRegisterChatAndDispatchCommand() {
        when(commandDispatcher.dispatch("/start", chatId)).thenReturn(new TextCommandResult("ok"));

        handler.handle(chatId, "/start");

        verify(registrationService).ensureRegistered(chatId);
        verify(commandDispatcher).dispatch("/start", chatId);
        verify(messageSender).send(chatId, "ok");
    }

    @Test
    void handle_shouldHandleCancel() {
        when(commandDispatcher.dispatch("/cancel", chatId)).thenReturn(new TextCommandResult("cancelled"));

        handler.handle(chatId, "/cancel");

        verify(userStateStorage).setState(chatId, UserState.NONE);
        verify(commandDispatcher).dispatch("/cancel", chatId);
        verify(messageSender).send(chatId, "cancelled");
    }

    @Test
    void handle_shouldUseDialogProcessorWhenInState() {
        when(userStateStorage.getState(chatId)).thenReturn(UserState.WAITING_LINK);
        when(dialogProcessor.process(chatId, "input")).thenReturn(new TextCommandResult("dialog"));

        handler.handle(chatId, "input");

        verify(dialogProcessor).process(chatId, "input");
        verify(commandDispatcher, never()).dispatch(anyString(), anyLong());
        verify(messageSender).send(chatId, "dialog");
    }

    @Test
    void handle_shouldFallbackToCommandIfDialogReturnsNull() {
        when(userStateStorage.getState(chatId)).thenReturn(UserState.WAITING_LINK);
        when(dialogProcessor.process(chatId, "input")).thenReturn(null);
        when(commandDispatcher.dispatch("input", chatId)).thenReturn(new TextCommandResult("command"));

        handler.handle(chatId, "input");

        verify(dialogProcessor).process(chatId, "input");
        verify(userStateStorage).setState(chatId, UserState.NONE);
        verify(commandDispatcher).dispatch("input", chatId);
        verify(messageSender).send(chatId, "command");
    }

    @Test
    void handle_shouldExecuteCommandIfCommandReceivedDuringDialog() {
        when(userStateStorage.getState(chatId)).thenReturn(UserState.WAITING_LINK);
        when(commandDispatcher.dispatch("/list", chatId)).thenReturn(new TextCommandResult("list"));

        handler.handle(chatId, "/list");

        verify(userStateStorage).setState(chatId, UserState.NONE);
        verify(commandDispatcher).dispatch("/list", chatId);
        verify(messageSender).send(chatId, "list");
        verify(dialogProcessor, never()).process(anyLong(), anyString());
    }

    @Test
    void handle_shouldSendErrorMessageOnException() {
        doThrow(new RuntimeException("fail")).when(registrationService).ensureRegistered(chatId);

        handler.handle(chatId, "/start");

        verify(messageSender).send(eq(chatId), contains("Внутренняя ошибка"));
    }
}

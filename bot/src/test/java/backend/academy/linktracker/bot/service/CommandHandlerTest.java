package backend.academy.linktracker.bot.service;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.BaseBotUnitTest;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.bot.state.UserStateStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CommandHandlerTest extends BaseBotUnitTest {

    private ChatRegistrationService registrationService;
    private CommandDispatcher commandDispatcher;
    private DialogProcessor dialogProcessor;
    private MessageSender messageSender;
    private UserStateStorage userStateStorage;
    private RateLimiter rateLimiter;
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
        rateLimiter = mock(RateLimiter.class);
        when(rateLimiter.tryAcquire(anyLong())).thenReturn(true);
        handler = new CommandHandler(
                registrationService,
                commandDispatcher,
                dialogProcessor,
                messageSender,
                userStateStorage,
                getMessage,
                rateLimiter);
        when(userStateStorage.getState(anyLong())).thenReturn(UserState.NONE);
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
        verify(commandDispatcher).dispatch("/cancel", chatId);
        verify(messageSender).send(chatId, "cancelled");
        verify(userStateStorage, never()).setState(anyLong(), any());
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
        verify(commandDispatcher).dispatch("input", chatId);
        verify(messageSender).send(chatId, "command");
        verify(userStateStorage).setState(chatId, UserState.NONE);
    }

    @Test
    void handle_shouldNotExecuteCommandIfCommandReceivedDuringDialog() {
        // ARRANGE
        when(userStateStorage.getState(chatId)).thenReturn(UserState.WAITING_LINK);
        // ACT
        handler.handle(chatId, "/list");
        // ASSERT
        verify(commandDispatcher, never()).dispatch(eq("/list"), anyLong());
        verify(messageSender).send(eq(chatId), anyString());
        verify(userStateStorage, never()).setState(eq(chatId), any());
    }

    @Test
    void handle_shouldSendErrorMessageOnException() {
        // ARRANGE
        doThrow(new RuntimeException("fail")).when(registrationService).ensureRegistered(chatId);
        // ACT
        handler.handle(chatId, "/start");
        // ASSERT
        verify(messageSender).send(eq(chatId), eq("command.internal_error"));
    }

    @Test
    void handle_shouldRejectRequestWhenRateLimitExceeded() {
        when(rateLimiter.tryAcquire(chatId)).thenReturn(false);
        handler.handle(chatId, "/start");
        verify(messageSender).send(eq(chatId), eq("command.rate_limit"));
        verify(registrationService, never()).ensureRegistered(anyLong());
        verify(commandDispatcher, never()).dispatch(anyString(), anyLong());
    }
}

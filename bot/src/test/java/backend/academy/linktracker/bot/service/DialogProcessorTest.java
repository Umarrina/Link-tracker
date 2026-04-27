package backend.academy.linktracker.bot.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.bot.state.UserStateStorage;
import java.util.Locale;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;

class DialogProcessorTest {

    private UserStateStorage userStateStorage;
    private ScrapperClient scrapperClient;
    private MessageSource messageSource;
    private DialogProcessor dialogProcessor;

    private final Long chatId = 123L;
    private final String validLink = "https://github.com/user/repo";
    private final String invalidLink = "not a url";

    @BeforeEach
    void setUp() {
        // ARRANGE
        userStateStorage = mock(UserStateStorage.class);
        scrapperClient = mock(ScrapperClient.class);
        dialogProcessor = new DialogProcessor(userStateStorage, scrapperClient);

        when(messageSource.getMessage(anyString(), any(), any(Locale.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void process_shouldReturnNullIfStateIsNone() {
        // ARRANGE
        when(userStateStorage.getState(chatId)).thenReturn(UserState.NONE);

        // ACT
        CommandResult result = dialogProcessor.process(chatId, "any");

        // ASSERT
        assertThat(result).isNull();
    }

    @Test
    void waitingLink_withValidLink_shouldSetPendingAndMoveToWaitingTag() {
        // ARRANGE
        when(userStateStorage.getState(chatId)).thenReturn(UserState.WAITING_LINK);

        // ACT
        CommandResult result = dialogProcessor.process(chatId, validLink);

        // ASSERT
        assertThat(result.getText()).isEqualTo("command.track.prompt.tags");
        verify(userStateStorage).setPendingLink(chatId, validLink);
        verify(userStateStorage).setState(chatId, UserState.WAITING_TAG);
    }

    @Test
    void waitingLink_withInvalidLink_shouldReturnError() {
        // ARRANGE
        when(userStateStorage.getState(chatId)).thenReturn(UserState.WAITING_LINK);

        // ACT
        CommandResult result = dialogProcessor.process(chatId, invalidLink);

        // ASSERT
        assertThat(result.getText()).isEqualTo("command.track.error.invalid_link");
        verify(userStateStorage, never()).setPendingLink(anyLong(), anyString());
    }

    @Test
    void waitingTag_withTags_shouldAddLinkAndResetState() {
        // ARRANGE
        when(userStateStorage.getState(chatId)).thenReturn(UserState.WAITING_TAG);
        when(userStateStorage.getPendingLink(chatId)).thenReturn(validLink);

        // ACT
        CommandResult result = dialogProcessor.process(chatId, "work, bug");

        // ASSERT
        assertThat(result.getText()).isEqualTo("command.track.success");
        verify(scrapperClient).addLink(chatId, validLink, Set.of("work", "bug"));
        verify(userStateStorage).setState(chatId, UserState.NONE);
    }

    @Test
    void waitingTag_withSkip_shouldAddLinkWithEmptyTags() {
        // ARRANGE
        when(userStateStorage.getState(chatId)).thenReturn(UserState.WAITING_TAG);
        when(userStateStorage.getPendingLink(chatId)).thenReturn(validLink);

        // ACT
        CommandResult result = dialogProcessor.process(chatId, "/skip");

        // ASSERT
        assertThat(result.getText()).isEqualTo("command.track.success");
        verify(scrapperClient).addLink(chatId, validLink, Set.of());
        verify(userStateStorage).setState(chatId, UserState.NONE);
    }

    @Test
    void waitingTag_withAlreadyTracked_shouldReturnError() {
        // ARRANGE
        when(userStateStorage.getState(chatId)).thenReturn(UserState.WAITING_TAG);
        when(userStateStorage.getPendingLink(chatId)).thenReturn(validLink);
        doThrow(new RuntimeException("already_tracked")).when(scrapperClient).addLink(anyLong(), anyString(), anySet());

        // ACT
        CommandResult result = dialogProcessor.process(chatId, "work");

        // ASSERT
        assertThat(result.getText()).isEqualTo("command.track.error.already_tracked");
        verify(userStateStorage, never()).setState(chatId, UserState.NONE);
    }

    @Test
    void waitingTag_withoutPendingLink_shouldResetState() {
        // ARRANGE
        when(userStateStorage.getState(chatId)).thenReturn(UserState.WAITING_TAG);
        when(userStateStorage.getPendingLink(chatId)).thenReturn(null);

        // ACT
        CommandResult result = dialogProcessor.process(chatId, "work");

        // ASSERT
        assertThat(result.getText()).isEqualTo("command.track.error.no_link");
        verify(userStateStorage).setState(chatId, UserState.NONE);
    }

    @Test
    void waitingUntrack_withValidLink_shouldRemoveLinkAndReset() {
        // ARRANGE
        when(userStateStorage.getState(chatId)).thenReturn(UserState.WAITING_UNTRACK_LINK);
        doNothing().when(scrapperClient).removeLink(chatId, validLink);

        // ACT
        CommandResult result = dialogProcessor.process(chatId, validLink);

        // ASSERT
        assertThat(result.getText()).isEqualTo("command.untrack.success");
        verify(scrapperClient).removeLink(chatId, validLink);
        verify(userStateStorage).setState(chatId, UserState.NONE);
    }

    @Test
    void waitingUntrack_withInvalidLink_shouldReturnError() {
        // ARRANGE
        when(userStateStorage.getState(chatId)).thenReturn(UserState.WAITING_UNTRACK_LINK);

        // ACT
        CommandResult result = dialogProcessor.process(chatId, invalidLink);

        // ASSERT
        assertThat(result.getText()).isEqualTo("command.untrack.error.invalid_link");
        verify(scrapperClient, never()).removeLink(anyLong(), anyString());
    }
}

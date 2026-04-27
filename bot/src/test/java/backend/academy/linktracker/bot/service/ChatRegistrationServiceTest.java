package backend.academy.linktracker.bot.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.exception.ScrapperServerException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ChatRegistrationServiceTest {

    private ScrapperClient scrapperClient;
    private ChatRegistrationService service;

    @BeforeEach
    void setUp() {
        // ARRANGE
        scrapperClient = mock(ScrapperClient.class);
        service = new ChatRegistrationService(scrapperClient);
    }

    @Test
    void ensureRegistered_shouldCallRegisterOnce() {
        // ARRANGE
        doNothing().when(scrapperClient).registerChat(1L);

        // ACT
        service.ensureRegistered(1L);
        service.ensureRegistered(1L);

        // ASSERT
        verify(scrapperClient, times(1)).registerChat(1L);
    }

    @Test
    void ensureRegistered_shouldThrowIfRegisterFails() {
        // ARRANGE
        doThrow(new ScrapperServerException("error")).when(scrapperClient).registerChat(1L);

        // ACT & ASSERT
        assertThatThrownBy(() -> service.ensureRegistered(1L))
            .isInstanceOf(ScrapperServerException.class)
            .hasMessageContaining("Failed to register chat");
    }
}

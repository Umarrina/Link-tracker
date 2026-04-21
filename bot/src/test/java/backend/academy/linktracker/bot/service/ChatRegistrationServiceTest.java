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
        scrapperClient = mock(ScrapperClient.class);
        service = new ChatRegistrationService(scrapperClient);
    }

    @Test
    void ensureRegistered_shouldCallRegisterOnce() {
        doNothing().when(scrapperClient).registerChat(1L);

        service.ensureRegistered(1L);
        service.ensureRegistered(1L);

        verify(scrapperClient, times(1)).registerChat(1L);
    }

    @Test
    void ensureRegistered_shouldThrowIfRegisterFails() {
        doThrow(new ScrapperServerException("error")).when(scrapperClient).registerChat(1L);

        assertThatThrownBy(() -> service.ensureRegistered(1L))
                .isInstanceOf(ScrapperServerException.class)
                .hasMessageContaining("Failed to register chat");
    }
}

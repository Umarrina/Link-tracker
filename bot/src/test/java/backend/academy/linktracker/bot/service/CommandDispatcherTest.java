package backend.academy.linktracker.bot.service;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class CommandDispatcherTest {

    private final CommandDispatcher dispatcher = new CommandDispatcher();

    @Test
    void shouldReturnWelcomeMessageForStartCommand() {
        // Act
        String response = dispatcher.dispatch("/start");

        // Assert
        assertThat(response).contains("Добро пожаловать");
    }

    @Test
    void shouldReturnHelpMessageForHelpCommand() {
        // Act
        String response = dispatcher.dispatch("/help");

        // Assert
        assertThat(response)
            .contains("/start")
            .contains("/help");
    }

    @Test
    void shouldReturnErrorMessageForUnknownCommand() {
        // Act
        String response = dispatcher.dispatch("/unknown");

        // Assert
        assertThat(response).contains("Неизвестная команда");
    }
}

package backend.academy.linktracker.bot.command;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.bot.BaseBotUnitTest;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StartCommandTest extends BaseBotUnitTest {

    private StartCommand command;

    @BeforeEach
    void setUp() {
        // ARRANGE
        command = new StartCommand(messageSource, getMessage);
    }

    @Test
    void shouldReturnWelcomeMessage() {
        // ARRANGE
        CommandContext ctx = new CommandContext(123L, "/start");
        // ACT
        CommandResult result = command.execute(ctx);
        // ASSERT
        assertThat(result.getText()).isEqualTo("command.start.message");
    }

    @Test
    void shouldReturnCorrectCommandAndDescription() {
        // ACT
        String actualCommand = command.getCommand();
        String actualDescription = command.getDescription();
        // ASSERT
        assertThat(actualCommand).isEqualTo("/start");
        assertThat(actualDescription).isEqualTo("command.start.description");
    }
}

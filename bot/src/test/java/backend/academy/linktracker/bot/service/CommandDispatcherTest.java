//package backend.academy.linktracker.bot.service;
//
//import static org.assertj.core.api.Assertions.assertThat;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.mock;
//import static org.mockito.Mockito.when;
//
//import backend.academy.linktracker.bot.command.model.Command;
//import backend.academy.linktracker.bot.command.model.CommandContext;
//import backend.academy.linktracker.bot.command.model.CommandResult;
//import backend.academy.linktracker.bot.command.model.TextCommandResult;
//import java.util.List;
//import java.util.Locale;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.context.MessageSource;
//
//class CommandDispatcherTest {
//
//    private CommandDispatcher dispatcher;
//    private MessageSource messageSource;
//
//    @BeforeEach
//    public void setup() {
//        messageSource = mock(MessageSource.class);
//        when(messageSource.getMessage("command.unknown", null, Locale.getDefault()))
//                .thenReturn("Неизвестная команда. Воспользуйтесь /help.");
//
//        Command startCommand = mock(Command.class);
//        when(startCommand.getCommand()).thenReturn("/start");
//        when(startCommand.execute(any(CommandContext.class)))
//                .thenReturn(new TextCommandResult(
//                        "Добро пожаловать! Используйте /help, чтобы посмотреть доступные команды."));
//
//        Command helpCommand = mock(Command.class);
//        when(helpCommand.getCommand()).thenReturn("/help");
//        when(helpCommand.execute(any(CommandContext.class)))
//                .thenReturn(new TextCommandResult("/start - Начать работу\n/help - Показать список команд"));
//
//        dispatcher = new CommandDispatcher(List.of(startCommand, helpCommand), messageSource);
//    }
//
//    @Test
//    void shouldReturnWelcomeMessageForStartCommand() {
//        // Act
//        CommandResult response = dispatcher.dispatch("/start", 12l);
//
//        // Assert
//        assertThat(response.getText()).contains("Добро пожаловать");
//    }
//
//    @Test
//    void shouldReturnHelpMessageForHelpCommand() {
//        // Act
//        CommandResult response = dispatcher.dispatch("/help", 12l);
//
//        // Assert
//        assertThat(response.getText()).contains("/start").contains("/help");
//    }
//
//    @Test
//    void shouldReturnErrorMessageForUnknownCommand() {
//        // Act
//        CommandResult response = dispatcher.dispatch("/unknown", 12l);
//
//        // Assert
//        assertThat(response.getText()).contains("Неизвестная команда");
//    }
//}

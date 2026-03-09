package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.command.model.BaseCommand;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;
import java.util.Locale;

@Component
public class StartCommand extends BaseCommand {
    public StartCommand(MessageSource messageSource) {
        super(messageSource);
    }

    @Override
    public CommandResult execute(CommandContext commandContext) {
        String text = messageSource.getMessage("command.start.message", null, Locale.getDefault());
        return new TextCommandResult(text);
    }

    @Override
    public String getCommand() {
        return "/start";
    }

    @Override
    public String getDescription() {
        return messageSource.getMessage("command.start.description", null, Locale.getDefault());
    }
}

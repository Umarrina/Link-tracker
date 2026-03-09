package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.command.model.BaseCommand;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import org.springframework.context.MessageSource;
import java.util.Locale;

public class HelpCommand extends BaseCommand {
    public HelpCommand(MessageSource messageSource) {
        super(messageSource);
    }

    @Override
    public CommandResult execute(CommandContext commandContext) {
        String text = messageSource.getMessage("command.help.message", null, Locale.getDefault());
        return new TextCommandResult(text);
    }

    @Override
    public String getCommand() {
        return "/help";
    }

    @Override
    public String getDescription() {
        return messageSource.getMessage("command.help.description", null, Locale.getDefault());
    }


}

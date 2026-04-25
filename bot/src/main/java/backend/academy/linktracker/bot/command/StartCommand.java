package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.command.model.BaseCommand;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import static backend.academy.linktracker.bot.util.GetMessage.getMessage;

@Component
public class StartCommand extends BaseCommand {
    public StartCommand(MessageSource messageSource) {
        super(messageSource);
    }

    @Override
    public CommandResult execute(CommandContext commandContext) {
        return new TextCommandResult(getMessage("command.start.message"));
    }

    @Override
    public String getCommand() {
        return "/start";
    }

    @Override
    public String getDescription() {
        return getMessage("command.start.description");
    }
}

package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.command.model.BaseCommand;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.util.GetMessage;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

@Component
public class StartCommand extends BaseCommand {
    public StartCommand(MessageSource messageSource, GetMessage getMessage) {
        super(messageSource, getMessage);
    }

    @Override
    public CommandResult execute(CommandContext commandContext) {
        return new TextCommandResult(getMessage.execute("command.start.message"));
    }

    @Override
    public String getCommand() {
        return "/start";
    }

    @Override
    public String getDescription() {
        return getMessage.execute("command.start.description");
    }
}

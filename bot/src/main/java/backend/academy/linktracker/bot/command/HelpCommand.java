package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.command.model.BaseCommand;
import backend.academy.linktracker.bot.command.model.Command;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Locale;

@Component
public class HelpCommand extends BaseCommand {
    private final List<Command> commands;

    public HelpCommand(MessageSource messageSource, List<Command> commands) {
        super(messageSource);
        this.commands = commands;
    }

    @Override
    public CommandResult execute(CommandContext commandContext) {
        StringBuilder message = new StringBuilder();
        message.append(messageSource.getMessage("command.help.message", null, Locale.getDefault())).append("\n");
        for (Command command : commands) {
            message.append(command.getCommand()).append(" - ").append(command.getDescription()).append("\n");
        }
        return new TextCommandResult(message.toString());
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

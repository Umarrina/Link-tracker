package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.command.model.BaseCommand;
import backend.academy.linktracker.bot.command.model.Command;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import java.util.List;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

@Component
public class HelpCommand extends BaseCommand {
    private final List<Command> allCommands;

    public HelpCommand(MessageSource messageSource, List<Command> allCommands) {
        super(messageSource);
        this.allCommands = allCommands;
    }

    @Override
    public CommandResult execute(CommandContext ctx) {
        StringBuilder message = new StringBuilder();
        message.append(getMessage("command.help.message")).append("\n");
        for (Command cmd : allCommands) {
            if (!cmd.getCommand().equals("/help")) { // пропускаем себя
                message.append(cmd.getCommand())
                        .append(" - ")
                        .append(cmd.getDescription())
                        .append("\n");
            }
        }
        // в цикле сама команда help игнорируется даже без условия
        // условие поставлено для предотвращения теоретических проблем, которые могут возникнуть
        // если вдруг все же в цикле подтянется команда help
        message.append(getCommand() + " - " + getDescription() + "\n");
        return new TextCommandResult(message.toString());
    }

    @Override
    public String getCommand() {
        return "/help";
    }

    @Override
    public String getDescription() {
        return getMessage("command.help.description");
    }
}

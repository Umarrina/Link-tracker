package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.command.model.BaseCommand;
import backend.academy.linktracker.bot.command.model.Command;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import backend.academy.linktracker.bot.util.GetMessage;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

@Component
public class HelpCommand extends BaseCommand {
    private final List<Command> allCommands;

    public HelpCommand(MessageSource messageSource,
                       GetMessage getMessage,
                       List<Command> allCommands) {
        super(messageSource, getMessage);
        this.allCommands = allCommands;
    }

    @Override
    public CommandResult execute(CommandContext ctx) {
        String commandList = allCommands.stream()
                .filter(cmd -> !cmd.getCommand().equals("/help"))
                .sorted(Comparator.comparing(Command::getCommand))
                .map(cmd -> cmd.getCommand() + " - " + cmd.getDescription())
                .collect(Collectors.joining("%n"));
        String result = getMessage.execute("command.help.message") + "%n" + commandList + "%n" + getCommand() + " - "
                + getDescription();
        // в цикле сама команда help игнорируется даже без условия
        // условие поставлено для предотвращения теоретических проблем, которые могут возникнуть
        // если вдруг все же в цикле подтянется команда help
        return new TextCommandResult(result);
    }

    @Override
    public String getCommand() {
        return "/help";
    }

    @Override
    public String getDescription() {
        return getMessage.execute("command.help.description");
    }
}

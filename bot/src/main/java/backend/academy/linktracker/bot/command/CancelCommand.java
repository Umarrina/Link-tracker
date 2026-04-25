package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.command.model.BaseCommand;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.state.UserStateStorage;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import static backend.academy.linktracker.bot.util.GetMessage.getMessage;

@Component
public class CancelCommand extends BaseCommand {
    private final UserStateStorage userStateStorage;

    public CancelCommand(MessageSource messageSource, UserStateStorage userStateStorage) {
        super(messageSource);
        this.userStateStorage = userStateStorage;
    }

    @Override
    public CommandResult execute(CommandContext commandContext) {
        userStateStorage.setState(commandContext.chatId(), null);
        return new TextCommandResult(getMessage("command.cancel.message"));
    }

    @Override
    public String getCommand() {
        return "/cancel";
    }

    @Override
    public String getDescription() {
        return getMessage("command.cancel.description");
    }
}

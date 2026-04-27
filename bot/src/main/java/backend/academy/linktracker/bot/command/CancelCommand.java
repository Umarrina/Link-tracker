package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.command.model.BaseCommand;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.state.UserStateStorage;
import backend.academy.linktracker.bot.util.GetMessage;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

@Component
public class CancelCommand extends BaseCommand {
    private final UserStateStorage userStateStorage;

    public CancelCommand(MessageSource messageSource,
                         GetMessage getMessage,
                         UserStateStorage userStateStorage) {
        super(messageSource, getMessage);
        this.userStateStorage = userStateStorage;
    }

    @Override
    public CommandResult execute(CommandContext commandContext) {
        userStateStorage.setState(commandContext.chatId(), null);
        return new TextCommandResult(getMessage.execute("command.cancel.message"));
    }

    @Override
    public String getCommand() {
        return "/cancel";
    }

    @Override
    public String getDescription() {
        return getMessage.execute("command.cancel.description");
    }
}

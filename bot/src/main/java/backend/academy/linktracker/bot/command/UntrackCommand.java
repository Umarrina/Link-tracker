package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.command.model.BaseCommand;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.bot.state.UserStateStorage;
import backend.academy.linktracker.bot.util.GetMessage;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

@Component
public class UntrackCommand extends BaseCommand {
    private final UserStateStorage userStateStorage;

    public UntrackCommand(MessageSource messageSource, GetMessage getMessage, UserStateStorage userStateStorage) {
        super(messageSource, getMessage);
        this.userStateStorage = userStateStorage;
    }

    @Override
    public CommandResult execute(CommandContext commandContext) {
        userStateStorage.setState(commandContext.chatId(), UserState.WAITING_UNTRACK_LINK);
        return new TextCommandResult(getMessage.execute("command.untrack.prompt.link"));
    }

    @Override
    public String getCommand() {
        return "/untrack";
    }

    @Override
    public String getDescription() {
        return getMessage.execute("command.untrack.description");
    }
}

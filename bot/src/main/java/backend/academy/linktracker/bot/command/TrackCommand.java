package backend.academy.linktracker.bot.command;

import static backend.academy.linktracker.bot.util.GetMessage.getMessage;

import backend.academy.linktracker.bot.command.model.BaseCommand;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.bot.state.UserStateStorage;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

@Component
public class TrackCommand extends BaseCommand {
    private final UserStateStorage userStateStorage;

    public TrackCommand(MessageSource messageSource, UserStateStorage userStateStorage) {
        super(messageSource);
        this.userStateStorage = userStateStorage;
    }

    @Override
    public CommandResult execute(CommandContext commandContext) {
        userStateStorage.setState(commandContext.chatId(), UserState.WAITING_LINK);
        return new TextCommandResult(getMessage("command.track.prompt.link"));
    }

    @Override
    public String getCommand() {
        return "/track";
    }

    @Override
    public String getDescription() {
        return getMessage("command.track.description");
    }
}

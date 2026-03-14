package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.command.model.BaseCommand;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.bot.state.UserStateStorage;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

@Component
public class UntrackCommand extends BaseCommand {
    private final ScrapperClient scrapperClient;
    private final UserStateStorage userStateStorage;

    public UntrackCommand(MessageSource messageSource, ScrapperClient scrapperClient, UserStateStorage userStateStorage) {
        super(messageSource);
        this.scrapperClient = scrapperClient;
        this.userStateStorage = userStateStorage;
    }

    @Override
    public CommandResult execute(CommandContext commandContext) {
        userStateStorage.setState(commandContext.chatId(), UserState.WAITING_UNTRACK_LINK);
        return new TextCommandResult(getMessage("command.untrack.prompt.link"));
    }

    @Override
    public String getCommand() {
        return "/untrack";
    }

    @Override
    public String getDescription() {
        return getMessage("command.untrack.description");
    }
}

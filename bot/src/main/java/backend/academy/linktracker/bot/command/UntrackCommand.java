package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.command.model.BaseCommand;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

@Component
public class UntrackCommand extends BaseCommand {
    private final ScrapperClient scrapperClient;

    public UntrackCommand(MessageSource messageSource, ScrapperClient scrapperClient) {
        super(messageSource);
        this.scrapperClient = scrapperClient;
    }

    @Override
    public CommandResult execute(CommandContext commandContext) {
        String text = commandContext.text().trim();
        if (text.equals("/untrack")) {
            return new TextCommandResult(getMessage("command.untrack.usage"));
        }
        String link = text.substring("/untrack".length()).trim();
        if (link.isEmpty()) {
            return new TextCommandResult(getMessage("command.untrack.error.missing_link"));
        }
        try {
            scrapperClient.removeLink(commandContext.chatId(), link);
            return new TextCommandResult(getMessage("command.untrack.success"));
        } catch (Exception e) {
            return new TextCommandResult(getMessage("command.untrack.error.generic", e.getMessage()));
        }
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

package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.command.model.BaseCommand;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.dto.LinkResponse;
import backend.academy.linktracker.bot.dto.ListLinksResponse;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

@Component
public class ListCommand extends BaseCommand {
    private final ScrapperClient scrapperClient;

    public ListCommand(MessageSource messageSource, ScrapperClient scrapperClient) {
        super(messageSource);
        this.scrapperClient = scrapperClient;
    }

    @Override
    public CommandResult execute(CommandContext ctx) {
        String text = ctx.text().trim();
        String tag = null;
        if (text.length() > "/list".length()) {
            tag = text.substring("/list".length()).trim();
            if (tag.isEmpty()) tag = null;
        }

        ListLinksResponse response = scrapperClient.getLinks(ctx.chatId(), tag);
        if (response.links() == null || response.links().isEmpty()) {
            return new TextCommandResult(getMessage("command.list.empty"));
        }

        StringBuilder sb = new StringBuilder();
        if (tag != null) {
            sb.append(getMessage("command.list.filtered_header", tag)).append("\n");
        } else {
            sb.append(getMessage("command.list.header")).append("\n");
        }

        for (LinkResponse link : response.links()) {
            if (link.tags() != null && !link.tags().isEmpty()) {
                String tagsStr = String.join(", ", link.tags());
                sb.append(getMessage("command.list.item_with_tags", link.url(), tagsStr))
                        .append("\n");
            } else {
                sb.append(getMessage("command.list.item", link.url())).append("\n");
            }
        }
        return new TextCommandResult(sb.toString());
    }

    @Override
    public String getCommand() {
        return "/list";
    }

    @Override
    public String getDescription() {
        return getMessage("command.list.description");
    }
}

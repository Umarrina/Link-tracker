package backend.academy.linktracker.bot.command;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.command.model.BaseCommand;
import backend.academy.linktracker.bot.command.model.CommandContext;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.dto.LinkResponse;
import backend.academy.linktracker.bot.dto.ListLinksResponse;
import backend.academy.linktracker.bot.exception.ScrapperApiException;
import backend.academy.linktracker.bot.service.LinkMessageFormatter;
import backend.academy.linktracker.bot.util.GetMessage;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

@Component
public class ListCommand extends BaseCommand {
    private static final Logger log = LoggerFactory.getLogger(ListCommand.class);
    private static final Pattern TAG_PATTERN = Pattern.compile("^/list\\s+(\\S+)");

    private final ScrapperClient scrapperClient;
    private final LinkMessageFormatter linkMessageFormatter;

    public ListCommand(
            MessageSource messageSource,
            GetMessage getMessage,
            ScrapperClient scrapperClient,
            LinkMessageFormatter linkMessageFormatter) {
        super(messageSource, getMessage);
        this.scrapperClient = scrapperClient;
        this.linkMessageFormatter = linkMessageFormatter;
    }

    @Override
    public CommandResult execute(CommandContext ctx) {
        String text = ctx.text().trim();
        String tag = null;
        Matcher matcher = TAG_PATTERN.matcher(text);
        if (matcher.matches()) {
            tag = matcher.group(1);
        }
        final String finalTag = tag;

        try {
            ListLinksResponse response = scrapperClient.getLinks(ctx.chatId());
            List<LinkResponse> filteredLinks = response.links();
            if (finalTag != null) {
                filteredLinks = filteredLinks.stream()
                        .filter(link -> link.tags() != null && link.tags().contains(finalTag))
                        .collect(Collectors.toList());
            }
            String formatted = linkMessageFormatter.formatList(filteredLinks, tag);
            return new TextCommandResult(formatted);
        } catch (ScrapperApiException e) {
            log.error("Scrapper API error while getting links for chat {}", ctx.chatId(), e);
            return new TextCommandResult(getMessage.execute("command.list.error.scrapper_unavailable"));
        } catch (Exception e) {
            log.error("Unexpected error while getting links for chat {}", ctx.chatId(), e);
            return new TextCommandResult(getMessage.execute("command.list.error.generic"));
        }
    }

    @Override
    public String getCommand() {
        return "/list";
    }

    @Override
    public String getDescription() {
        return getMessage.execute("command.list.description");
    }
}

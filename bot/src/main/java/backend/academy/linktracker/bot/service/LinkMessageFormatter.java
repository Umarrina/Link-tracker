package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.dto.LinkResponse;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Locale;


@Service
public class LinkMessageFormatter {
    private final MessageSource messageSource;

    public LinkMessageFormatter(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String formatList(List<LinkResponse> links, String tag) {
        if (links == null || links.isEmpty()) {
            return messageSource.getMessage("command.list.empty", null, Locale.getDefault());
        }

        StringBuilder sb = new StringBuilder();
        if (tag != null) {
            sb.append(messageSource.getMessage("command.list.filtered_header", new Object[]{tag}, Locale.getDefault()))
                .append("\n");
        } else {
            sb.append(messageSource.getMessage("command.list.header", null, Locale.getDefault()))
                .append("\n");
        }

        for (LinkResponse link : links) {
            if (link.tags() != null && !link.tags().isEmpty()) {
                String tagsStr = String.join(", ", link.tags());
                sb.append(messageSource.getMessage(
                        "command.list.item_with_tags",
                        new Object[]{link.url(), tagsStr},
                        Locale.getDefault()))
                    .append("\n");
            } else {
                sb.append(messageSource.getMessage(
                        "command.list.item",
                        new Object[]{link.url()},
                        Locale.getDefault()))
                    .append("\n");
            }
        }
        return sb.toString();
    }
}

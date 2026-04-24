package backend.academy.linktracker.bot.dto;

import java.util.List;

public record LinkUpdateService (
    Long id,
    String url,
    String description,
    List<Long> tgChatIds) {

    public LinkUpdateService (LinkUpdate linkUpdate) {
        this(linkUpdate.id(), linkUpdate.url(), linkUpdate.description(), linkUpdate.tgChatIds());
    }
}

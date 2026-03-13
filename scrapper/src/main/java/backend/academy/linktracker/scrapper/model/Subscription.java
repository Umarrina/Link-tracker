package backend.academy.linktracker.scrapper.model;

import java.util.Set;

public class Subscription {
    private final Long chatId;
    private final Link link;
    private Set<String> tags;

    public Subscription(Long chatId, Link link, Set<String> tags) {
        this.chatId = chatId;
        this.link = link;
        this.tags = tags;
    }

    public Long getChatId() {
        return chatId;
    }

    public Link getLink() {
        return link;
    }

    public Set<String> getTags() {
        return tags;
    }

}

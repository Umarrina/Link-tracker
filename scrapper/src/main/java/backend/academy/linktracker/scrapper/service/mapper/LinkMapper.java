package backend.academy.linktracker.scrapper.service.mapper;

import backend.academy.linktracker.scrapper.dto.request.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.service.model.LinkServiceData;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class LinkMapper {

    public LinkServiceData toDomain(AddLinkRequest request, Long chatId) {
        return new LinkServiceData(null, request.link(), Timestamp.from(Instant.now()), request.tags(), chatId);
    }

    public Link toEntity(LinkServiceData data) {
        Link link = new Link(data.url());
        if (data.lastUpdated() != null) {
            link.setLastUpdated(data.lastUpdated());
        }
        return link;
    }

    public Subscription toSubscriptionEntity(LinkServiceData data, Link link) {
        return new Subscription(data.chatId(), link, data.tags());
    }

    public LinkServiceData toDomain(Link entity, Set<String> tags, Long chatId) {
        return new LinkServiceData(entity.getId(), entity.getUrl(), entity.getLastUpdated(), tags, chatId);
    }

    public LinkServiceData toDomain(Subscription subscription) {
        return toDomain(subscription.getLink(), subscription.getTags(), subscription.getChatId());
    }

    public LinkResponse toResponse(LinkServiceData data) {
        return new LinkResponse(data.id(), data.url(), data.tags(), List.of());
    }
}

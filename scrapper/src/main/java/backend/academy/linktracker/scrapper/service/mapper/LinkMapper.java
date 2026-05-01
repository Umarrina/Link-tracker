package backend.academy.linktracker.scrapper.service.mapper;

import backend.academy.linktracker.scrapper.dto.request.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.service.model.LinkServiceData;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

@Component
public class LinkMapper {

    public LinkServiceData toDomain(AddLinkRequest request, Long chatId) {
        return new LinkServiceData(
            null,
            request.link(),
            OffsetDateTime.now(),
            request.tags(),
            chatId
        );
    }

    public Link toEntity(LinkServiceData data) {
        Link link = new Link(data.url());
        link.setLastUpdated(data.lastUpdated());
        return link;
    }

    public Subscription toSubscriptionEntity(LinkServiceData data, Link link) {
        return new Subscription(data.chatId(), link, data.tags());
    }

    public LinkServiceData toDomain(Link entity, Set<String> tags, Long chatId) {
        return new LinkServiceData(
            entity.getId(),
            entity.getUrl(),
            entity.getLastUpdated(),
            tags,
            chatId
        );
    }

    public LinkServiceData toDomain(Subscription subscription) {
        return toDomain(subscription.getLink(), subscription.getTags(), subscription.getChatId());
    }

    public LinkResponse toResponse(LinkServiceData data) {
        return new LinkResponse(data.id(), data.url(), data.tags(), List.of());
    }
}

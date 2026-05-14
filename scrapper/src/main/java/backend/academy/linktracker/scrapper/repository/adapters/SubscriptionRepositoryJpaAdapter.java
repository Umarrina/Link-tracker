package backend.academy.linktracker.scrapper.repository.adapters;

import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.orm.entity.ChatEntity;
import backend.academy.linktracker.scrapper.orm.entity.LinkEntity;
import backend.academy.linktracker.scrapper.orm.entity.LinkTag;
import backend.academy.linktracker.scrapper.orm.entity.LinkTagId;
import backend.academy.linktracker.scrapper.orm.entity.SubscriptionEntity;
import backend.academy.linktracker.scrapper.orm.entity.SubscriptionId;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repository.jpa.ChatRepositoryJpa;
import backend.academy.linktracker.scrapper.repository.jpa.LinkRepositoryJpa;
import backend.academy.linktracker.scrapper.repository.jpa.LinkTagRepositoryJpa;
import backend.academy.linktracker.scrapper.repository.jpa.SubscriptionRepositoryJpa;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
public class SubscriptionRepositoryJpaAdapter implements SubscriptionRepository {

    private final SubscriptionRepositoryJpa subscriptionRepositoryJpa;
    private final ChatRepositoryJpa chatRepositoryJpa;
    private final LinkRepositoryJpa linkRepositoryJpa;
    private final LinkTagRepositoryJpa linkTagRepositoryJpa;

    @Override
    @Transactional
    public Subscription save(Subscription subscription) {
        Long chatId = subscription.getChatId();
        Link link = subscription.getLink();

        ChatEntity chatEntity = chatRepositoryJpa.findById(chatId).orElseGet(() -> {
            ChatEntity newChat = new ChatEntity();
            newChat.setId(chatId);
            return chatRepositoryJpa.save(newChat);
        });

        LinkEntity linkEntity = linkRepositoryJpa.findByUrl(link.getUrl()).orElseGet(() -> {
            LinkEntity newLink = new LinkEntity();
            newLink.setUrl(link.getUrl());
            newLink.setLastUpdated(link.getLastUpdated());
            return linkRepositoryJpa.save(newLink);
        });

        SubscriptionId subId = new SubscriptionId(chatId, linkEntity.getId());
        SubscriptionEntity subscriptionEntity = subscriptionRepositoryJpa
                .findById(subId)
                .orElseGet(() -> {
                    SubscriptionEntity newSub = new SubscriptionEntity();
                    newSub.setId(subId);
                    newSub.setChatEntity(chatEntity);
                    newSub.setLinkEntity(linkEntity);
                    return subscriptionRepositoryJpa.save(newSub);
                });

        linkTagRepositoryJpa.deleteByChatIdAndLinkId(chatId, linkEntity.getId());
        if (subscription.getTags() != null) {
            for (String tag : subscription.getTags()) {
                LinkTagId tagId = new LinkTagId(chatId, linkEntity.getId(), tag);
                if (!linkTagRepositoryJpa.existsById(tagId)) {
                    LinkTag linkTag = new LinkTag(chatEntity, linkEntity, tag);
                    linkTagRepositoryJpa.save(linkTag);
                }
            }
        }

        return mapToModel(subscriptionEntity);
    }

    @Override
    public List<Subscription> findByChatId(Long chatId) {
        return subscriptionRepositoryJpa.findById_ChatId(chatId).stream()
                .map(this::mapToModel)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(Long chatId, String url) {
        linkRepositoryJpa.findByUrl(url).ifPresent(link -> {
            Long linkId = link.getId();
            subscriptionRepositoryJpa.deleteByIdChatIdAndIdLinkId(chatId, linkId);
            linkTagRepositoryJpa.deleteByChatIdAndLinkId(chatId, linkId);
            if (subscriptionRepositoryJpa.countByLinkEntityId(linkId) == 0) {
                linkRepositoryJpa.deleteById(linkId);
            }
        });
    }

    @Override
    public List<Subscription> findByLink(Link link) {
        Long linkId = link.getId();
        if (linkId == null) {
            return List.of();
        }
        return subscriptionRepositoryJpa.findByLinkEntity_Id(linkId).stream()
                .map(this::mapToModel)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteByChatId(Long chatId) {
        linkTagRepositoryJpa.deleteByChatId(chatId);
        subscriptionRepositoryJpa.deleteByIdChatId(chatId);
    }

    @Override
    public Map<Long, List<Subscription>> findSubscriptionsByLinkIds(List<Long> linkIds) {
        if (linkIds == null || linkIds.isEmpty()) {
            return Map.of();
        }
        return subscriptionRepositoryJpa.findByLinkEntity_IdIn(linkIds).stream()
                .map(this::mapToModel)
                .collect(Collectors.groupingBy(s -> s.getLink().getId()));
    }

    @Override
    public List<Subscription> findAll() {
        return subscriptionRepositoryJpa.findAll().stream()
                .map(this::mapToModel)
                .collect(Collectors.toList());
    }

    private Subscription mapToModel(SubscriptionEntity entity) {
        Long chatId = entity.getId().getChatId();
        LinkEntity linkEntity = entity.getLinkEntity();
        Link link = new Link(linkEntity.getUrl());
        link.setId(linkEntity.getId());
        link.setLastUpdated(linkEntity.getLastUpdated());

        Set<String> tags = linkTagRepositoryJpa.findByChatEntity_IdAndLinkEntity_Id(chatId, linkEntity.getId()).stream()
                .map(linkTag -> linkTag.getId().getTag())
                .collect(Collectors.toSet());

        return new Subscription(chatId, link, tags);
    }
}

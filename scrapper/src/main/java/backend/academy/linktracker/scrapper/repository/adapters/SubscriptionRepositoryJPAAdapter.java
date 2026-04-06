package backend.academy.linktracker.scrapper.repository.adapters;

import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.orm.entity.ChatEntity;
import backend.academy.linktracker.scrapper.orm.entity.LinkEntity;
import backend.academy.linktracker.scrapper.orm.entity.LinkTag;
import backend.academy.linktracker.scrapper.orm.entity.SubscriptionEntity;
import backend.academy.linktracker.scrapper.orm.entity.SubscriptionId;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repository.jpa.ChatRepositoryJPA;
import backend.academy.linktracker.scrapper.repository.jpa.LinkRepositoryJPA;
import backend.academy.linktracker.scrapper.repository.jpa.LinkTagRepositoryJPA;
import backend.academy.linktracker.scrapper.repository.jpa.SubscriptionRepositoryJPA;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;

public class SubscriptionRepositoryJPAAdapter implements SubscriptionRepository {

    private final SubscriptionRepositoryJPA subscriptionRepository;
    private final ChatRepositoryJPA chatRepository;
    private final LinkRepositoryJPA linkRepository;
    private final LinkTagRepositoryJPA linkTagRepository;

    public SubscriptionRepositoryJPAAdapter(
            SubscriptionRepositoryJPA subscriptionRepository,
            ChatRepositoryJPA chatRepository,
            LinkRepositoryJPA linkRepository,
            LinkTagRepositoryJPA linkTagRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.chatRepository = chatRepository;
        this.linkRepository = linkRepository;
        this.linkTagRepository = linkTagRepository;
    }

    @Override
    @Transactional
    public void save(Subscription subscription) {
        Long chatId = subscription.getChatId();
        Link link = subscription.getLink();

        ChatEntity chat = chatRepository.findById(chatId).orElseGet(() -> chatRepository.save(new ChatEntity(chatId)));

        LinkEntity linkEntity = linkRepository.findByUrl(link.getUrl()).orElseGet(() -> {
            LinkEntity newLink = new LinkEntity(link.getUrl());
            newLink.setLastUpdated(link.getLastUpdated());
            return linkRepository.save(newLink);
        });

        SubscriptionId id = new SubscriptionId(chatId, linkEntity.getId());
        if (!subscriptionRepository.existsById(id)) {
            SubscriptionEntity entity = new SubscriptionEntity(chat, linkEntity);
            subscriptionRepository.save(entity);
        }

        linkTagRepository.deleteByChatEntity_IdAndLinkEntity_Id(chatId, linkEntity.getId());
        if (subscription.getTags() != null) {
            for (String tag : subscription.getTags()) {
                LinkTag linkTag = new LinkTag(chat, linkEntity, tag);
                linkTagRepository.save(linkTag);
            }
        }
    }

    @Override
    @Transactional
    public void delete(Long chatId, String url) {
        linkRepository.findByUrl(url).ifPresent(link -> {
            Long linkId = link.getId();
            linkTagRepository.deleteByChatEntity_IdAndLinkEntity_Id(chatId, linkId);
            subscriptionRepository.deleteByIdChatIdAndIdLinkId(chatId, linkId);
        });
    }

    @Override
    public List<Subscription> findByChatId(Long chatId) {
        return subscriptionRepository.findByIdChatId(chatId).stream()
                .map(this::toSubscription)
                .collect(Collectors.toList());
    }

    @Override
    public Collection<Subscription> findAll() {
        return subscriptionRepository.findAll().stream()
                .map(this::toSubscription)
                .collect(Collectors.toList());
    }

    @Override
    public List<Subscription> findByLink(Link link) {
        return subscriptionRepository.findByLinkId(link.getId()).stream()
                .map(this::toSubscription)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteByChatId(Long chatId) {
        List<SubscriptionEntity> subscriptions = subscriptionRepository.findByIdChatId(chatId);
        for (SubscriptionEntity sub : subscriptions) {
            linkTagRepository.deleteByChatEntity_IdAndLinkEntity_Id(
                    chatId, sub.getLinkEntity().getId());
        }
        subscriptionRepository.deleteByIdChatId(chatId);
    }

    private Subscription toSubscription(SubscriptionEntity entity) {
        Long chatId = entity.getChatEntity().getId();
        Link link = new Link(entity.getLinkEntity().getUrl());
        link.setId(entity.getLinkEntity().getId());
        link.setLastUpdated(entity.getLinkEntity().getLastUpdated());

        Set<String> tags =
                linkTagRepository
                        .findByChatEntity_IdAndLinkEntity_Id(
                                chatId, entity.getLinkEntity().getId())
                        .stream()
                        .map(lt -> lt.getId().getTag())
                        .collect(Collectors.toSet());

        return new Subscription(chatId, link, tags);
    }
}

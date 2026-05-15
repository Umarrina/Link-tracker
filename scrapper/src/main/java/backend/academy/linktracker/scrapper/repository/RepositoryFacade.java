package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
public class RepositoryFacade {
    private final ChatRepository chatRepository;
    private final LinkRepository linkRepository;
    private final SubscriptionRepository subscriptionRepository;

    public RepositoryFacade(
            ChatRepository chatRepository,
            LinkRepository linkRepository,
            SubscriptionRepository subscriptionRepository) {
        this.chatRepository = chatRepository;
        this.linkRepository = linkRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    public Optional<Chat> findById(Long id) {
        return chatRepository.findById(id);
    }

    public Chat save(Chat chat) {
        return chatRepository.save(chat);
    }

    public void deleteById(Long id) {
        chatRepository.deleteById(id);
    }

    public boolean existsById(Long id) {
        return chatRepository.existsById(id);
    }

    public Collection<Chat> findAllChats() {
        return chatRepository.findAll();
    }

    public Link save(Link link) {
        return linkRepository.save(link);
    }

    public Optional<Link> findByUrl(String url) {
        return linkRepository.findByUrl(url);
    }

    public Collection<Link> findAllLinks(Pageable pageable) {
        return linkRepository.findAll(pageable);
    }

    public boolean existsByUrl(String url) {
        return linkRepository.existsByUrl(url);
    }

    public void deleteByUrl(String url) {
        linkRepository.deleteByUrl(url);
    }

    public void save(Subscription subscription) {
        subscriptionRepository.save(subscription);
    }

    public void delete(Long chatId, String url) {
        subscriptionRepository.delete(chatId, url);
    }

    public List<Subscription> findByChatId(Long chatId) {
        return subscriptionRepository.findByChatId(chatId);
    }

    public Collection<Subscription> findAllSubscriptions() {
        return subscriptionRepository.findAll();
    }

    public List<Subscription> findByLink(Link link) {
        return subscriptionRepository.findByLink(link);
    }

    public void deleteByChatId(Long chatId) {
        subscriptionRepository.deleteByChatId(chatId);
    }

    public Map<Long, List<Subscription>> findSubscriptionsByLinkIds(List<Long> linkIds) {
        return subscriptionRepository.findSubscriptionsByLinkIds(linkIds);
    }

    public boolean existsSubscription(Long chatId, String url) {
        return subscriptionRepository.existsByChatIdAndUrl(chatId, url);
    }
}

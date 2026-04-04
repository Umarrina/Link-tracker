package backend.academy.linktracker.scrapper.repository.inMemory;

import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

//@Repository
public class SubscriptionRepositoryInMemory implements SubscriptionRepository {
    private final Map<Long, List<Subscription>> subscriptionsByChat = new ConcurrentHashMap<>();

    public void save(Subscription subscription) {
        subscriptionsByChat
                .computeIfAbsent(subscription.getChatId(), k -> new CopyOnWriteArrayList<>())
                .add(subscription);
    }

    public void delete(Long chatId, String url) {
        List<Subscription> subs = subscriptionsByChat.get(chatId);
        if (subs != null) {
            subs.removeIf(sub -> sub.getLink().getUrl().equals(url));
            if (subs.isEmpty()) {
                subscriptionsByChat.remove(chatId);
            }
        }
    }

    public List<Subscription> findByChatId(Long chatId) {
        return subscriptionsByChat.getOrDefault(chatId, List.of());
    }

    public Collection<Subscription> findAll() {
        return subscriptionsByChat.values().stream().flatMap(List::stream).collect(Collectors.toList());
    }

    public List<Subscription> findByLink(Link link) {
        return findAll().stream().filter(sub -> sub.getLink().equals(link)).collect(Collectors.toList());
    }

    public void deleteByChatId(Long chatId) {
        subscriptionsByChat.remove(chatId);
    }
}

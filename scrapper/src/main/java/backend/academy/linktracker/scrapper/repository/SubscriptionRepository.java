package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface SubscriptionRepository {

    Subscription save(Subscription subscription);

    void delete(Long chatId, String url);

    List<Subscription> findByChatId(Long chatId);

    Collection<Subscription> findAll();

    List<Subscription> findByLink(Link link);

    void deleteByChatId(Long chatId);

    Map<Long, List<Subscription>> findSubscriptionsByLinkIds(List<Long> linkIds);

    boolean existsByChatIdAndUrl(Long chatId, String url);
}

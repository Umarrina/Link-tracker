package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import java.util.Collection;
import java.util.List;

public interface SubscriptionRepository {

    void save(Subscription subscription);

    void delete(Long chatId, String url);

    List<Subscription> findByChatId(Long chatId);

    Collection<Subscription> findAll();

    List<Subscription> findByLink(Link link);

    void deleteByChatId(Long chatId);
}

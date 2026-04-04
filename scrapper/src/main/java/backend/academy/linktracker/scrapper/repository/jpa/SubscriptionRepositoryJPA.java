package backend.academy.linktracker.scrapper.repository.jpa;

import backend.academy.linktracker.scrapper.orm.entity.SubscriptionEntity;
import backend.academy.linktracker.scrapper.orm.entity.SubscriptionId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SubscriptionRepositoryJPA extends JpaRepository<SubscriptionEntity, SubscriptionId> {
    List<SubscriptionEntity> findByIdChatId(Long chatId);
    // TODO @Query
    List<SubscriptionEntity> findByLinkId(Long linkId);
    void deleteByIdChatIdAndIdLinkId(Long chatId, Long linkId);
    void deleteByIdChatId(Long chatId);
}

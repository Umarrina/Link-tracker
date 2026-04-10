package backend.academy.linktracker.scrapper.repository.jpa;

import backend.academy.linktracker.scrapper.orm.entity.SubscriptionEntity;
import backend.academy.linktracker.scrapper.orm.entity.SubscriptionId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SubscriptionRepositoryJPA extends JpaRepository<SubscriptionEntity, SubscriptionId> {
    List<SubscriptionEntity> findByIdChatId(Long chatId);

    @Query("SELECT s FROM SubscriptionEntity s WHERE s.linkEntity.id = :linkId")
    List<SubscriptionEntity> findByLinkId(Long linkId);

    void deleteByIdChatIdAndIdLinkId(Long chatId, Long linkId);

    void deleteByIdChatId(Long chatId);
}

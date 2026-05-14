package backend.academy.linktracker.scrapper.repository.jpa;

import backend.academy.linktracker.scrapper.orm.entity.SubscriptionEntity;
import backend.academy.linktracker.scrapper.orm.entity.SubscriptionId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface SubscriptionRepositoryJpa extends JpaRepository<SubscriptionEntity, SubscriptionId> {

    List<SubscriptionEntity> findById_ChatId(Long chatId);

    Optional<SubscriptionEntity> findById_ChatIdAndId_LinkId(Long chatId, Long linkId);

    @Modifying
    @Transactional
    @Query("DELETE FROM SubscriptionEntity s WHERE s.id.chatId = :chatId")
    void deleteByIdChatId(@Param("chatId") Long chatId);

    @Modifying
    @Transactional
    @Query("DELETE FROM SubscriptionEntity s WHERE s.id.chatId = :chatId AND s.linkEntity.id = :linkId")
    void deleteByIdChatIdAndIdLinkId(@Param("chatId") Long chatId, @Param("linkId") Long linkId);

    long countByLinkEntityId(Long linkId);

    List<SubscriptionEntity> findByLinkEntity_Id(Long linkId);

    List<SubscriptionEntity> findByLinkEntity_IdIn(List<Long> linkIds);
}

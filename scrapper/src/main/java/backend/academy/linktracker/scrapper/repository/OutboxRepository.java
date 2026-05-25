package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.orm.entity.OutboxEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface OutboxRepository extends JpaRepository<OutboxEntity, Long> {
    List<OutboxEntity> findByProcessedAtIsNullOrderByCreatedAtAsc();

    @Modifying
    @Transactional
    @Query("UPDATE OutboxEntity o SET o.processedAt = CURRENT_TIMESTAMP WHERE o.id = :id")
    void markAsProcessed(Long id);
}

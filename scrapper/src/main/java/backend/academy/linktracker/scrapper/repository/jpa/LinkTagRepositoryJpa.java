package backend.academy.linktracker.scrapper.repository.jpa;

import backend.academy.linktracker.scrapper.orm.entity.LinkTag;
import backend.academy.linktracker.scrapper.orm.entity.LinkTagId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface LinkTagRepositoryJpa extends JpaRepository<LinkTag, LinkTagId> {

    List<LinkTag> findByChatEntity_IdAndLinkEntity_Id(Long chatId, Long linkId);

    @Modifying
    @Transactional
    @Query("DELETE FROM LinkTag lt WHERE lt.chatEntity.id = :chatId AND lt.linkEntity.id = :linkId")
    void deleteByChatIdAndLinkId(@Param("chatId") Long chatId, @Param("linkId") Long linkId);

    @Modifying
    @Transactional
    @Query("DELETE FROM LinkTag lt WHERE lt.chatEntity.id = :chatId")
    void deleteByChatId(@Param("chatId") Long chatId);
}

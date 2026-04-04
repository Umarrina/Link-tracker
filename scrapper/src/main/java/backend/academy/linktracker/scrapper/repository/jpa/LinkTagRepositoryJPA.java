package backend.academy.linktracker.scrapper.repository.jpa;

import backend.academy.linktracker.scrapper.orm.entity.LinkTag;
import backend.academy.linktracker.scrapper.orm.entity.LinkTagId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LinkTagRepositoryJPA extends JpaRepository<LinkTag, LinkTagId> {
    List<LinkTag> findByChatEntity_IdAndLinkEntity_Id(Long chatId, Long linkId);
    void deleteByChatEntity_IdAndLinkEntity_Id(Long chatId, Long linkId);
}

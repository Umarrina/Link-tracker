package backend.academy.linktracker.scrapper.repository.adapters;

import backend.academy.linktracker.scrapper.repository.LinkTagRepository;
import backend.academy.linktracker.scrapper.repository.jpa.LinkTagRepositoryJPA;
import backend.academy.linktracker.scrapper.repository.jpa.ChatRepositoryJPA;
import backend.academy.linktracker.scrapper.repository.jpa.LinkRepositoryJPA;
import backend.academy.linktracker.scrapper.orm.entity.ChatEntity;
import backend.academy.linktracker.scrapper.orm.entity.LinkEntity;
import backend.academy.linktracker.scrapper.orm.entity.LinkTag;
import backend.academy.linktracker.scrapper.orm.entity.LinkTagId;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;
import java.util.stream.Collectors;

public class LinkTagRepositoryJPAAdapter implements LinkTagRepository {

    private final LinkTagRepositoryJPA linkTagRepositoryJPA;
    private final ChatRepositoryJPA chatRepositoryJPA;
    private final LinkRepositoryJPA linkRepositoryJPA;

    public LinkTagRepositoryJPAAdapter(LinkTagRepositoryJPA linkTagRepositoryJPA,
                                       ChatRepositoryJPA chatRepositoryJPA,
                                       LinkRepositoryJPA linkRepositoryJPA) {
        this.linkTagRepositoryJPA = linkTagRepositoryJPA;
        this.chatRepositoryJPA = chatRepositoryJPA;
        this.linkRepositoryJPA = linkRepositoryJPA;
    }

    @Override
    @Transactional
    public void save(Long chatId, Long linkId, String tag) {
        ChatEntity chat = chatRepositoryJPA.findById(chatId)
            .orElseThrow(() -> new RuntimeException("Chat not found: " + chatId));
        LinkEntity link = linkRepositoryJPA.findById(linkId)
            .orElseThrow(() -> new RuntimeException("Link not found: " + linkId));
        LinkTagId id = new LinkTagId(chatId, linkId, tag);
        if (!linkTagRepositoryJPA.existsById(id)) {
            LinkTag linkTag = new LinkTag(chat, link, tag);
            linkTagRepositoryJPA.save(linkTag);
        }
    }

    @Override
    public Set<String> findTagsByChatIdAndLinkId(Long chatId, Long linkId) {
        return linkTagRepositoryJPA.findByChatEntity_IdAndLinkEntity_Id(chatId, linkId).stream()
            .map(lt -> lt.getId().getTag())
            .collect(Collectors.toSet());
    }

    @Override
    @Transactional
    public void deleteByChatIdAndLinkId(Long chatId, Long linkId) {
        linkTagRepositoryJPA.deleteByChatEntity_IdAndLinkEntity_Id(chatId, linkId);
    }
}

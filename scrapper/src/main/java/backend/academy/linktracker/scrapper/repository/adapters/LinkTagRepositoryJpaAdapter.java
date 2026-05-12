package backend.academy.linktracker.scrapper.repository.adapters;

import backend.academy.linktracker.scrapper.orm.entity.ChatEntity;
import backend.academy.linktracker.scrapper.orm.entity.LinkEntity;
import backend.academy.linktracker.scrapper.orm.entity.LinkTag;
import backend.academy.linktracker.scrapper.orm.entity.LinkTagId;
import backend.academy.linktracker.scrapper.repository.LinkTagRepository;
import backend.academy.linktracker.scrapper.repository.jpa.ChatRepositoryJpa;
import backend.academy.linktracker.scrapper.repository.jpa.LinkRepositoryJpa;
import backend.academy.linktracker.scrapper.repository.jpa.LinkTagRepositoryJpa;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;

public class LinkTagRepositoryJpaAdapter implements LinkTagRepository {

    private final LinkTagRepositoryJpa linkTagRepository;
    private final ChatRepositoryJpa chatRepository;
    private final LinkRepositoryJpa linkRepository;

    public LinkTagRepositoryJpaAdapter(
            LinkTagRepositoryJpa linkTagRepository,
            ChatRepositoryJpa chatRepository,
            LinkRepositoryJpa linkRepository) {
        this.linkTagRepository = linkTagRepository;
        this.chatRepository = chatRepository;
        this.linkRepository = linkRepository;
    }

    @Override
    @Transactional
    public void save(Long chatId, Long linkId, String tag) {
        ChatEntity chat =
                chatRepository.findById(chatId).orElseThrow(() -> new RuntimeException("Chat not found: " + chatId));
        LinkEntity link =
                linkRepository.findById(linkId).orElseThrow(() -> new RuntimeException("Link not found: " + linkId));
        LinkTagId id = new LinkTagId(chatId, linkId, tag);
        if (!linkTagRepository.existsById(id)) {
            LinkTag linkTag = new LinkTag(chat, link, tag);
            linkTagRepository.save(linkTag);
        }
    }

    @Override
    public Set<String> findTagsByChatIdAndLinkId(Long chatId, Long linkId) {
        return linkTagRepository.findByChatEntity_IdAndLinkEntity_Id(chatId, linkId).stream()
                .map(lt -> lt.getId().getTag())
                .collect(Collectors.toSet());
    }

    @Override
    @Transactional
    public void deleteByChatIdAndLinkId(Long chatId, Long linkId) {
        linkTagRepository.deleteByChatEntity_IdAndLinkEntity_Id(chatId, linkId);
    }
}

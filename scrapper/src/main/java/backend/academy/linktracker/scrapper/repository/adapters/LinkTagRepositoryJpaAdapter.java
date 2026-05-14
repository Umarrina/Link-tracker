package backend.academy.linktracker.scrapper.repository.adapters;

import backend.academy.linktracker.scrapper.orm.entity.LinkTag;
import backend.academy.linktracker.scrapper.orm.entity.LinkTagId;
import backend.academy.linktracker.scrapper.repository.LinkTagRepository;
import backend.academy.linktracker.scrapper.repository.jpa.LinkTagRepositoryJpa;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LinkTagRepositoryJpaAdapter implements LinkTagRepository {

    private final LinkTagRepositoryJpa linkTagRepository;

    @Override
    public void save(Long chatId, Long linkId, String tag) {
        LinkTagId id = new LinkTagId(chatId, linkId, tag);
        if (!linkTagRepository.existsById(id)) {
            LinkTag linkTag = new LinkTag();
            linkTag.setId(id);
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
    public void deleteByChatIdAndLinkId(Long chatId, Long linkId) {
        linkTagRepository.deleteByChatIdAndLinkId(chatId, linkId);
    }

    @Override
    public void deleteByChatId(Long chatId) {
        linkTagRepository.deleteByChatId(chatId);
    }
}

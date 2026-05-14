package backend.academy.linktracker.scrapper.repository;

import java.util.Set;
import org.springframework.transaction.annotation.Transactional;

public interface LinkTagRepository {
    void save(Long chatId, Long linkId, String tag);

    Set<String> findTagsByChatIdAndLinkId(Long chatId, Long linkId);

    void deleteByChatIdAndLinkId(Long chatId, Long linkId);

    @Transactional
    void deleteByChatId(Long chatId);
}

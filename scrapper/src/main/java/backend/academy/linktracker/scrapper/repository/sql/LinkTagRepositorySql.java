package backend.academy.linktracker.scrapper.repository.sql;

import backend.academy.linktracker.scrapper.repository.LinkTagRepository;
import java.util.HashSet;
import java.util.Set;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

public class LinkTagRepositorySql implements LinkTagRepository {

    private final JdbcTemplate jdbcTemplate;

    public LinkTagRepositorySql(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public void save(Long chatId, Long linkId, String tag) {
        String sql = "INSERT INTO link_tags (subscription_chat_id, subscription_link_id, tag) VALUES (?, ?, ?) "
                + "ON CONFLICT DO NOTHING";
        jdbcTemplate.update(sql, chatId, linkId, tag);
    }

    @Override
    public Set<String> findTagsByChatIdAndLinkId(Long chatId, Long linkId) {
        String sql = "SELECT tag FROM link_tags WHERE subscription_chat_id = ? AND subscription_link_id = ?";
        return new HashSet<>(jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("tag"), chatId, linkId));
    }

    @Override
    @Transactional
    public void deleteByChatIdAndLinkId(Long chatId, Long linkId) {
        String sql = "DELETE FROM link_tags WHERE subscription_chat_id = ? AND subscription_link_id = ?";
        jdbcTemplate.update(sql, chatId, linkId);
    }

    @Transactional
    @Override
    public void deleteByChatId(Long chatId) {
        String sql = "DELETE FROM link_tags WHERE subscription_chat_id = ?";
        jdbcTemplate.update(sql, chatId);
    }
}

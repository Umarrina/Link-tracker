package backend.academy.linktracker.scrapper.repository.sql;

import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.transaction.annotation.Transactional;

public class SubscriptionRepositorySql implements SubscriptionRepository {

    private final JdbcTemplate jdbcTemplate;

    public SubscriptionRepositorySql(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private void saveTag(Long chatId, Long linkId, String tag) {
        String sql = "INSERT INTO link_tags (subscription_chat_id, subscription_link_id, tag) VALUES (?, ?, ?) "
                + "ON CONFLICT DO NOTHING";
        jdbcTemplate.update(sql, chatId, linkId, tag);
    }

    private Set<String> findTags(Long chatId, Long linkId) {
        String sql = "SELECT tag FROM link_tags WHERE subscription_chat_id = ? AND subscription_link_id = ?";
        return new HashSet<>(jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("tag"), chatId, linkId));
    }

    private void deleteTagsByChatAndLink(Long chatId, Long linkId) {
        String sql = "DELETE FROM link_tags WHERE subscription_chat_id = ? AND subscription_link_id = ?";
        jdbcTemplate.update(sql, chatId, linkId);
    }

    private void deleteTagsByChat(Long chatId) {
        String sql = "DELETE FROM link_tags WHERE subscription_chat_id = ?";
        jdbcTemplate.update(sql, chatId);
    }

    private final RowMapper<Subscription> subscriptionRowMapper = (rs, rowNum) -> {
        Long chatId = rs.getLong("chat_id");
        Long linkId = rs.getLong("link_id");
        String url = rs.getString("url");
        Timestamp lastUpdated = rs.getTimestamp("last_updated");
        Link link = new Link(url);
        link.setId(linkId);
        link.setLastUpdated(lastUpdated);
        Set<String> tags = findTags(chatId, linkId);
        return new Subscription(chatId, link, tags);
    };

    @Override
    @Transactional
    public Subscription save(Subscription subscription) {
        Long chatId = subscription.getChatId();
        Link link = subscription.getLink();

        String linkSql = "INSERT INTO links (id, url, last_updated) VALUES (?, ?, ?) "
                + "ON CONFLICT (url) DO UPDATE SET last_updated = EXCLUDED.last_updated RETURNING id";
        Long linkId =
                jdbcTemplate.queryForObject(linkSql, Long.class, link.getId(), link.getUrl(), link.getLastUpdated());
        if (linkId == null) {
            linkId = jdbcTemplate.queryForObject("SELECT id FROM links WHERE url = ?", Long.class, link.getUrl());
        }

        String subSql = "INSERT INTO subscriptions (chat_id, link_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
        jdbcTemplate.update(subSql, chatId, linkId);

        deleteTagsByChatAndLink(chatId, linkId);
        if (subscription.getTags() != null) {
            for (String tag : subscription.getTags()) {
                saveTag(chatId, linkId, tag);
            }
        }
        return subscription;
    }

    @Override
    public List<Subscription> findByChatId(Long chatId) {
        String sql = "SELECT s.chat_id, s.link_id, l.url, l.last_updated "
                + "FROM subscriptions s JOIN links l ON s.link_id = l.id WHERE s.chat_id = ?";
        return jdbcTemplate.query(sql, subscriptionRowMapper, chatId);
    }

    @Override
    @Transactional
    public void delete(Long chatId, String url) {
        Long linkId = jdbcTemplate.queryForObject("SELECT id FROM links WHERE url = ?", Long.class, url);
        if (linkId != null) {
            deleteTagsByChatAndLink(chatId, linkId);
            jdbcTemplate.update("DELETE FROM subscriptions WHERE chat_id = ? AND link_id = ?", chatId, linkId);
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM subscriptions WHERE link_id = ?", Integer.class, linkId);
            if (count == 0) {
                jdbcTemplate.update("DELETE FROM links WHERE id = ?", linkId);
            }
        }
    }

    @Override
    public List<Subscription> findByLink(Link link) {
        String sql = "SELECT s.chat_id, s.link_id, l.url, l.last_updated "
                + "FROM subscriptions s JOIN links l ON s.link_id = l.id WHERE l.id = ?";
        return jdbcTemplate.query(sql, subscriptionRowMapper, link.getId());
    }

    @Override
    @Transactional
    public void deleteByChatId(Long chatId) {
        deleteTagsByChat(chatId);
        jdbcTemplate.update("DELETE FROM subscriptions WHERE chat_id = ?", chatId);
    }

    @Override
    @SuppressFBWarnings("SQL_INJECTION_SPRING_JDBC")
    public Map<Long, List<Subscription>> findSubscriptionsByLinkIds(List<Long> linkIds) {
        if (linkIds == null || linkIds.isEmpty()) {
            return Collections.emptyMap();
        }
        String placeholders = String.join(",", Collections.nCopies(linkIds.size(), "?"));
        String sql =
                "SELECT s.chat_id, s.link_id, l.url, l.last_updated FROM subscriptions s JOIN links l ON s.link_id = l.id WHERE s.link_id IN ("
                        + placeholders + ")";
        List<Subscription> subscriptions = jdbcTemplate.query(sql, linkIds.toArray(), subscriptionRowMapper);
        return subscriptions.stream()
                .collect(Collectors.groupingBy(s -> s.getLink().getId()));
    }

    @Override
    public List<Subscription> findAll() {
        String sql = "SELECT s.chat_id, s.link_id, l.url, l.last_updated "
                + "FROM subscriptions s JOIN links l ON s.link_id = l.id";
        return jdbcTemplate.query(sql, subscriptionRowMapper);
    }

    @Override
    public boolean existsByChatIdAndUrl(Long chatId, String url) {
        String sql = """
        SELECT EXISTS(
            SELECT 1 FROM subscriptions s
            JOIN links l ON s.link_id = l.id
            WHERE s.chat_id = ? AND l.url = ?
        )
    """;
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, Boolean.class, chatId, url));
    }
}

package backend.academy.linktracker.scrapper.repository.sql;

import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.jdbc.core.JdbcTemplate;

public class SubscriptionRepositorySQL implements SubscriptionRepository {
    private final JdbcTemplate jdbcTemplate;

    public SubscriptionRepositorySQL(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void save(Subscription subscription) {
        Long chatId = subscription.getChatId();
        Long linkId = subscription.getLink().getId();
        jdbcTemplate.update(
                "insert into subscriptions (chat_id, link_id) values (?, ?) on conflict do nothing", chatId, linkId);
        jdbcTemplate.update(
                "delete from link_tags where subscription_chat_id = ? and subscription_link_id = ?", chatId, linkId);
        if (subscription.getTags() != null) {
            for (String tag : subscription.getTags()) {
                jdbcTemplate.update(
                        "insert into link_tags (subscription_chat_id, subscription_link_id, tag) values (?, ?, ?)",
                        chatId,
                        linkId,
                        tag);
            }
        }
    }

    @Override
    public void delete(Long chatId, String url) {
        Long linkId = jdbcTemplate.queryForObject("SELECT id FROM links WHERE url = ?", Long.class, url);
        jdbcTemplate.update("DELETE FROM subscriptions WHERE chat_id = ? AND link_id = ?", chatId, linkId);
        jdbcTemplate.update(
                "DELETE FROM link_tags WHERE subscription_chat_id = ? AND subscription_link_id = ?", chatId, linkId);
    }

    @Override
    public List<Subscription> findByChatId(Long chatId) {
        List<Subscription> subscriptions = new ArrayList<>();

        List<Long> linkIds =
                jdbcTemplate.queryForList("SELECT link_id FROM subscriptions WHERE chat_id = ?", Long.class, chatId);

        for (Long linkId : linkIds) {
            Map<String, Object> linkRow =
                    jdbcTemplate.queryForMap("SELECT id, url, last_updated FROM links WHERE id = ?", linkId);
            String url = (String) linkRow.get("url");
            Timestamp lastUpdated = (Timestamp) linkRow.get("last_updated");
            Link link = new Link(url);
            link.setId(linkId);
            link.setLastUpdated(lastUpdated);

            Set<String> tags = new HashSet<>();
            List<Map<String, Object>> tagRows = jdbcTemplate.queryForList(
                    "SELECT tag FROM link_tags WHERE subscription_chat_id = ? AND subscription_link_id = ?",
                    chatId,
                    linkId);
            for (Map<String, Object> row : tagRows) {
                tags.add((String) row.get("tag"));
            }

            Subscription subscription = new Subscription(chatId, link, tags);
            subscriptions.add(subscription);
        }
        return subscriptions;
    }

    @Override
    public Collection<Subscription> findAll() {
        List<Subscription> subscriptions = new ArrayList<>();

        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT chat_id, link_id FROM subscriptions");

        for (Map<String, Object> row : rows) {
            Long chatId = (Long) row.get("chat_id");
            Long linkId = (Long) row.get("link_id");

            Map<String, Object> linkRow =
                    jdbcTemplate.queryForMap("SELECT id, url, last_updated FROM links WHERE id = ?", linkId);
            String url = (String) linkRow.get("url");
            Timestamp lastUpdated = (Timestamp) linkRow.get("last_updated");
            Link link = new Link(url);
            link.setId(linkId);
            link.setLastUpdated(lastUpdated);

            Set<String> tags = new HashSet<>();
            List<Map<String, Object>> tagRows = jdbcTemplate.queryForList(
                    "SELECT tag FROM link_tags WHERE subscription_chat_id = ? AND subscription_link_id = ?",
                    chatId,
                    linkId);
            for (Map<String, Object> tagRow : tagRows) {
                tags.add((String) tagRow.get("tag"));
            }

            Subscription subscription = new Subscription(chatId, link, tags);
            subscriptions.add(subscription);
        }
        return subscriptions;
    }

    @Override
    public List<Subscription> findByLink(Link link) {
        List<Subscription> subscriptions = new ArrayList<>();
        List<Long> chatIds = jdbcTemplate.queryForList(
                "SELECT chat_id FROM subscriptions WHERE link_id = ?", Long.class, link.getId());
        for (Long chatId : chatIds) {
            Set<String> tags = new HashSet<>();
            List<Map<String, Object>> tagRows = jdbcTemplate.queryForList(
                    "select tag from link_tags WHERE subscription_chat_id = ? and subscription_link_id = ?",
                    chatId,
                    link.getId());
            for (Map<String, Object> tagRow : tagRows) {
                tags.add((String) tagRow.get("tag"));
            }
            Subscription subscription = new Subscription(chatId, link, tags);
            subscriptions.add(subscription);
        }
        return subscriptions;
    }

    @Override
    public void deleteByChatId(Long chatId) {
        jdbcTemplate.update("DELETE FROM link_tags WHERE subscription_chat_id = ?", chatId);
        jdbcTemplate.update("DELETE FROM subscriptions WHERE chat_id = ?", chatId);
    }
}

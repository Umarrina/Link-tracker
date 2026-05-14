package backend.academy.linktracker.scrapper.repository;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.scrapper.IntegrationTestBase;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

public abstract class SubscriptionRepositoryTestBase extends IntegrationTestBase {

    @Autowired
    protected SubscriptionRepository subscriptionRepository;

    @Autowired
    protected ChatRepository chatRepository;

    @Autowired
    protected LinkRepository linkRepository;

    @Test
    void saveAndFindByChatId() {
        chatRepository.save(new Chat(1l));
        Link link = linkRepository.save(new Link("https://github.com/test/repo"));
        subscriptionRepository.save(new Subscription(1l, link, Set.of("tag1", "tag2")));

        var subs = subscriptionRepository.findByChatId(1l);

        assertThat(subs).hasSize(1);
        assertThat(subs.get(0).getTags()).containsExactly("tag1", "tag2");
    }

    @Test
    void deleteSubscription() {
        Long id = 1l;
        String url = "https://github.com/test/repo1";
        chatRepository.save(new Chat(id));
        Link link = linkRepository.save(new Link(url));
        subscriptionRepository.save(new Subscription(id, link, Set.of()));
        subscriptionRepository.delete(id, url);

        assertThat(subscriptionRepository.findByChatId(id)).isEmpty();
    }

    @Test
    void findByLink() {
        Long id1 = 1l;
        Long id2 = 2l;
        chatRepository.save(new Chat(id1));
        chatRepository.save(new Chat(id2));
        Link link = linkRepository.save(new Link("https://github.com/common"));
        subscriptionRepository.save(new Subscription(id1, link, Set.of("a")));
        subscriptionRepository.save(new Subscription(id2, link, Set.of("b")));
        assertThat(subscriptionRepository.findByLink(link)).hasSize(2);
    }

    @Test
    void deleteByChatIdCascadeTags() {
        Long id = 1l;
        chatRepository.save(new Chat(id));
        Link link = linkRepository.save(new Link("https://github.com/common"));
        subscriptionRepository.save(new Subscription(id, link, Set.of("x", "y")));
        subscriptionRepository.deleteByChatId(id);

        assertThat(subscriptionRepository.findByChatId(5L)).isEmpty();

        Integer count = jdbcTemplate.queryForObject(
                "select count(*) from link_tags where subscription_chat_id = ?", Integer.class, id);
        assertThat(count).isZero();
    }
}

@TestPropertySource(properties = "app.access-type=SQL")
class SubscriptionRepositorySqlTest extends SubscriptionRepositoryTestBase {}

@TestPropertySource(properties = "app.access-type=ORM")
class SubscriptionRepositoryJpaTest extends SubscriptionRepositoryTestBase {}

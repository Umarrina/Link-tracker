package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.IntegrationTestBase;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public abstract class SubscriptionRepositoryTestBase extends IntegrationTestBase {

    @Autowired
    protected SubscriptionRepository subscriptionRepository;
    @Autowired
    protected ChatRepository chatRepository;
    @Autowired
    protected LinkRepository linkRepository;

    @Test
    void saveAndFindByChatId() {
        var subs1 = subscriptionRepository.findByChatId(1l);
        System.out.println(subs1);
        chatRepository.save(new Chat(1l));
        var subs2 = subscriptionRepository.findByChatId(1l);
        System.out.println(subs2);
        Link link = linkRepository.save(new Link("https://github.com/test/repo"));
        var subs3 = subscriptionRepository.findByChatId(1l);
        System.out.println(subs3);
        subscriptionRepository.save(new Subscription(1l, link, Set.of("tag1", "tag2")));

        var subs4 = subscriptionRepository.findByChatId(1l);
        System.out.println(subs4);

        assertThat(subs4).hasSize(1);
        assertThat(subs4.get(0).getTags()).containsExactly("tag1", "tag2");
    }
}

@TestPropertySource(properties = "app.access-type=SQL")
class SubscriptionRepositorySQLTest extends SubscriptionRepositoryTestBase {}

@TestPropertySource(properties = "app.access-type=ORM")
class SubscriptionRepositoryJPATest extends SubscriptionRepositoryTestBase {}

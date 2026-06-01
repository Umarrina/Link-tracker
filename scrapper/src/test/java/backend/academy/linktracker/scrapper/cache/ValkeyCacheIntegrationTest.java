package backend.academy.linktracker.scrapper.cache;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import backend.academy.linktracker.scrapper.IntegrationTestBase;
import backend.academy.linktracker.scrapper.client.LinkCheckerWrapper;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.RepositoryFacade;
import backend.academy.linktracker.scrapper.service.LinkService;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(
        properties = {
            "spring.kafka.admin.auto-create=false",
            "app.kafka.topic.replication-factor=1",
            "spring.data.redis.cluster.enabled=false",
            "spring.cache.type=redis"
        })
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class ValkeyCacheIntegrationTest extends IntegrationTestBase {

    @TestConfiguration
    static class TestConfig {
        @Bean
        @Primary
        public LinkCheckerWrapper testLinkCheckerWrapper() {
            return new LinkCheckerWrapper(new ArrayList<>()) {
                @Override
                public boolean isSupported(String url) {
                    return true;
                }
            };
        }
    }

    @Autowired
    private LinkService linkService;

    @Autowired
    private RepositoryFacade repositoryFacade;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private CacheManager cacheManager;

    private final Long testChatId = 123L;

    @BeforeEach
    void setUp() {
        if (chatRepository.existsById(testChatId)) {
            repositoryFacade.deleteByChatId(testChatId);
            chatRepository.deleteById(testChatId);
        }
        chatRepository.save(new Chat(testChatId));
        Cache cache = cacheManager.getCache("userLinks");
        if (cache != null) {
            cache.clear();
        }
    }

    @Test
    void testCacheWorks() {
        String url = "https://github.com/owner/repo";
        linkService.addLink(testChatId, url, Set.of());
        linkService.getLinks(testChatId);

        Cache cache = cacheManager.getCache("userLinks");
        assertThat(cache).isNotNull();
        assertThat(cache.get(testChatId)).isNotNull();

        linkService.removeLink(testChatId, url);
        linkService.addLink(testChatId, "https://another.com", Set.of());

        var thirdResult = linkService.getLinks(testChatId);
        assertThat(thirdResult).hasSize(1);
        assertThat(thirdResult.get(0).url()).isEqualTo("https://another.com");
    }

    @Test
    void testCacheEvictOnAdd() {
        linkService.addLink(testChatId, "https://new.com", Set.of());
        var links = linkService.getLinks(testChatId);
        assertThat(links).hasSize(1);
        assertThat(links.get(0).url()).isEqualTo("https://new.com");
    }

    @Test
    void testCacheEvictOnDelete() {
        String url = "https://to-delete.com";
        linkService.addLink(testChatId, url, Set.of());
        linkService.getLinks(testChatId);

        Cache cache = cacheManager.getCache("userLinks");
        assertThat(cache).isNotNull();
        assertThat(cache.get(testChatId)).isNotNull();

        linkService.removeLink(testChatId, url);

        await().atMost(Duration.ofSeconds(5))
                .pollInterval(Duration.ofMillis(100))
                .until(() -> cache.get(testChatId) == null);

        var afterDelete = linkService.getLinks(testChatId);
        assertThat(afterDelete).isEmpty();
    }
}

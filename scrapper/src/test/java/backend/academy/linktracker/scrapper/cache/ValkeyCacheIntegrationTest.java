package backend.academy.linktracker.scrapper.cache;

import backend.academy.linktracker.scrapper.IntegrationTestBase;
import backend.academy.linktracker.scrapper.client.LinkCheckerWrapper;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.RepositoryFacade;
import backend.academy.linktracker.scrapper.service.LinkService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
    "spring.kafka.admin.auto-create=false",
    "app.kafka.topic.replication-factor=1"
})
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
        // Полная очистка базы данных для данного чата
        if (chatRepository.existsById(testChatId)) {
            // Удаляем подписки и теги (каскадно)
            repositoryFacade.deleteByChatId(testChatId);
            // Удаляем сам чат
            chatRepository.deleteById(testChatId);
        }
        // Создаём чат заново
        chatRepository.save(new Chat(testChatId));

        // Очищаем кэш и ждём, чтобы изменения применились
        cacheManager.getCache("userLinks").clear();
        await().atMost(Duration.ofSeconds(2))
            .until(() -> cacheManager.getCache("userLinks").get(testChatId) == null);
    }

    @Test
    void testCacheWorks() {
        String url = "https://github.com/owner/repo";
        linkService.addLink(testChatId, url, Set.of());

        var firstResult = linkService.getLinks(testChatId);
        assertThat(firstResult).isNotEmpty();

        // Проверяем, что значение действительно попало в кэш
        await().atMost(Duration.ofSeconds(2))
            .until(() -> cacheManager.getCache("userLinks").get(testChatId) != null);

        linkService.removeLink(testChatId, url);
        linkService.addLink(testChatId, "https://another.com", Set.of());

        var thirdResult = linkService.getLinks(testChatId);
        assertThat(thirdResult).hasSize(1);
        assertThat(thirdResult.get(0).url()).isEqualTo("https://another.com");
    }

    @Test
    void testCacheEvictOnAdd() {
        // Добавляем ссылку – кэш должен заполниться
        linkService.addLink(testChatId, "https://new.com", Set.of());

        await().atMost(Duration.ofSeconds(2))
            .until(() -> {
                var links = linkService.getLinks(testChatId);
                return links.size() == 1 && links.get(0).url().equals("https://new.com");
            });
    }

    @Test
    void testCacheEvictOnDelete() {
        String url = "https://to-delete.com";
        linkService.addLink(testChatId, url, Set.of());

        // Заполняем кэш
        linkService.getLinks(testChatId);
        await().atMost(Duration.ofSeconds(2))
            .until(() -> cacheManager.getCache("userLinks").get(testChatId) != null);

        linkService.removeLink(testChatId, url);

        // Ждём, пока запись в кэше исчезнет
        await().atMost(Duration.ofSeconds(3))
            .until(() -> cacheManager.getCache("userLinks").get(testChatId) == null);

        var afterDelete = linkService.getLinks(testChatId);
        assertThat(afterDelete).isEmpty();
    }
}

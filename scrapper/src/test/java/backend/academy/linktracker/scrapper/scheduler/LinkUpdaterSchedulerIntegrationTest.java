package backend.academy.linktracker.scrapper.schesuler;

import backend.academy.linktracker.scrapper.IntegrationTestBase;
import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.scheduler.LinkUpdaterScheduler;
import backend.academy.linktracker.scrapper.service.LinkService;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Set;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@TestPropertySource(properties = {
    "app.scheduler.interval=100",
    "app.scheduler.batch-size=10",
    "app.github.token=fake",
    "app.stackoverflow.key=fake",
    "app.stackoverflow.access-token=fake"
})
public class LinkUpdaterSchedulerIntegrationTest extends IntegrationTestBase {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
        .options(wireMockConfig().dynamicPort())
        .build();

    @Autowired
    private ChatRepository chatRepository;
    @Autowired
    private LinkRepository linkRepository;
    @Autowired
    private SubscriptionRepository subscriptionRepository;
    @Autowired
    private LinkService linkService;
    @Autowired
    private BotClient botClient;
    @Autowired
    private LinkUpdaterScheduler scheduler;

    @TestConfiguration
    static class MockConfig {
        @Bean
        @Primary
        public BotClient mockBotClient() {
            return mock(BotClient.class);
        }
    }

    @Test
    void shouldDetectNewGitHubIssueAndSendNotification() throws Exception {
        Long chatId = 1L;
        chatRepository.save(new Chat(chatId));
        String url = "https://github.com/owner/repo";
        Link link = linkRepository.save(new Link(url));
        subscriptionRepository.save(new Subscription(chatId, link, Set.of()));

        wireMock.stubFor(WireMock.get(WireMock.urlPathMatching("/repos/owner/repo/issues.*"))
            .willReturn(WireMock.aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody("""
                                [
                                  {
                                    "title": "Bug in code",
                                    "user": {"login": "testuser"},
                                    "created_at": "2025-04-11T10:00:00Z",
                                    "body": "This is a critical bug"
                                  }
                                ]
                                """)));

        link.setLastUpdated(Timestamp.from(Instant.parse("2025-04-10T00:00:00Z")));
        linkRepository.save(link);

        scheduler.update();

        verify(botClient, timeout(5000)).sendUpdate(any());
    }
}

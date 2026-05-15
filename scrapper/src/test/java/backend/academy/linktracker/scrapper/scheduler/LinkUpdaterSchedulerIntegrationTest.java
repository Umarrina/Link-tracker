package backend.academy.linktracker.scrapper.scheduler;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.IntegrationTestBase;
import backend.academy.linktracker.scrapper.client.BotClient;
import backend.academy.linktracker.scrapper.client.GitHubClient;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.service.LinkUpdateService;
import backend.academy.linktracker.scrapper.updater.GitHubUpdateFetcher;
import backend.academy.linktracker.scrapper.updater.LinkUpdateFetcher;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import java.lang.reflect.Field;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.client.RestClient;

@TestPropertySource(
    properties = {
        "app.scheduler.interval=86400000",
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
    private LinkUpdaterScheduler scheduler;

    @Autowired
    private List<LinkUpdateFetcher> fetchers;

    @Autowired
    private GitHubClient gitHubClient;

    @Autowired
    private ApplicationContext applicationContext;

    private BotClient botClientMock;

    @BeforeEach
    void setUp() throws Exception {
        botClientMock = mock(BotClient.class);
        // Подменяем botClient в LinkUpdateService (теперь здесь)
        LinkUpdateService linkUpdateService = applicationContext.getBean(LinkUpdateService.class);
        Field botClientField = LinkUpdateService.class.getDeclaredField("botClient");
        botClientField.setAccessible(true);
        botClientField.set(linkUpdateService, botClientMock);

        // Подменяем RestClient в GitHubUpdateFetcher
        for (LinkUpdateFetcher fetcher : fetchers) {
            if (fetcher instanceof GitHubUpdateFetcher) {
                Field restClientField = GitHubUpdateFetcher.class.getDeclaredField("restClient");
                restClientField.setAccessible(true);
                RestClient wireMockRestClient =
                    RestClient.builder().baseUrl(wireMock.baseUrl()).build();
                restClientField.set(fetcher, wireMockRestClient);
            }
        }

        // Подменяем RestClient в GitHubClient
        Field gitHubClientRestClientField = GitHubClient.class.getDeclaredField("restClient");
        gitHubClientRestClientField.setAccessible(true);
        RestClient wireMockRestClient =
            RestClient.builder().baseUrl(wireMock.baseUrl()).build();
        gitHubClientRestClientField.set(gitHubClient, wireMockRestClient);
    }

    @Test
    void shouldDetectNewGitHubIssueAndSendNotification() throws Exception {
        Long chatId = 1L;
        chatRepository.save(new Chat(chatId));
        String url = "https://github.com/owner/repo";
        Link link = linkRepository.save(new Link(url));
        subscriptionRepository.save(new Subscription(chatId, link, Set.of()));

        link.setLastUpdated(Timestamp.from(Instant.parse("2025-04-10T00:00:00Z")));
        linkRepository.save(link);

        wireMock.stubFor(WireMock.get(WireMock.urlPathEqualTo("/repos/owner/repo"))
            .willReturn(WireMock.aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody("""
                                {
                                  "updated_at": "2025-04-11T12:00:00Z"
                                }
                                """)));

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

        scheduler.update();

        verify(botClientMock, timeout(5000)).sendUpdate(any());
    }
}

package backend.academy.linktracker.scrapper.scheduler;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.IntegrationTestBase;
import backend.academy.linktracker.scrapper.client.GitHubClient;
import backend.academy.linktracker.scrapper.client.sender.NotificationSender;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.model.UpdateEvent;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.service.LinkUpdateService;
import backend.academy.linktracker.scrapper.updater.GitHubUpdateFetcher;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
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
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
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
@Import(LinkUpdaterSchedulerIntegrationTest.FetcherTestConfig.class)
class LinkUpdaterSchedulerIntegrationTest extends IntegrationTestBase {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(WireMockConfiguration.wireMockConfig().dynamicPort())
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
    private LinkUpdateService linkUpdateService;

    @Autowired
    private GitHubClient gitHubClient;

    @Autowired
    private GitHubUpdateFetcher gitHubUpdateFetcher; // будет моком из конфигурации

    @TestConfiguration
    static class FetcherTestConfig {
        @Bean
        @Primary
        public GitHubUpdateFetcher mockGitHubUpdateFetcher() {
            return mock(GitHubUpdateFetcher.class);
        }
    }

    @BeforeEach
    void setUp() throws Exception {
        // подменяем отправитель уведомлений
        NotificationSender mockSender = mock(NotificationSender.class);
        Field senderField = LinkUpdateService.class.getDeclaredField("sender");
        senderField.setAccessible(true);
        senderField.set(linkUpdateService, mockSender);

        // настраиваем мок GitHubUpdateFetcher
        Timestamp now = Timestamp.from(Instant.now());
        UpdateEvent event = new UpdateEvent("Test issue", "testuser", now, "Preview", "ISSUE");
        when(gitHubUpdateFetcher.supports(anyString())).thenReturn(true);
        when(gitHubUpdateFetcher.fetchUpdates(anyString(), any())).thenReturn(List.of(event));

        // подменяем RestClient у реального GitHubClient (чтобы он не обращался в сеть, если всё же будет вызван)
        Field restClientField = GitHubClient.class.getDeclaredField("restClient");
        restClientField.setAccessible(true);
        RestClient wireMockRestClient =
                RestClient.builder().baseUrl(wireMock.baseUrl()).build();
        restClientField.set(gitHubClient, wireMockRestClient);

        wireMock.resetAll();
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

        // WireMock заглушка (на случай, если GitHubClient всё же вызовется)
        wireMock.stubFor(get("/repos/owner/repo")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"updated_at\":\"2025-04-11T12:00:00Z\"}")));

        scheduler.update();

        Field senderField = LinkUpdateService.class.getDeclaredField("sender");
        senderField.setAccessible(true);
        NotificationSender mockSender = (NotificationSender) senderField.get(linkUpdateService);
        verify(mockSender, timeout(5000).atLeastOnce()).send(any());
    }
}

package backend.academy.linktracker.scrapper.resilience;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.annotation.DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD;

import backend.academy.linktracker.scrapper.IntegrationTestBase;
import backend.academy.linktracker.scrapper.client.LinkChecker;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import java.sql.Timestamp;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@DirtiesContext(classMode = AFTER_EACH_TEST_METHOD)
class RetryTest extends IntegrationTestBase {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @Autowired
    @Qualifier("resilientGitHubClient")
    private LinkChecker gitHubClient;

    @BeforeEach
    void resetWireMock() {
        wireMock.resetMappings();
        wireMock.resetScenarios();
        wireMock.resetRequests();
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("app.github.base-url", wireMock::baseUrl);
        registry.add("app.github.token", () -> "fake");
        registry.add("resilience4j.retry.instances.githubClient.maxAttempts", () -> "3");
        registry.add("resilience4j.retry.instances.githubClient.waitDuration", () -> "100ms");
        registry.add(
                "resilience4j.retry.instances.githubClient.retryExceptions",
                () -> "org.springframework.web.client.HttpServerErrorException,java.io.IOException");
        registry.add(
                "resilience4j.retry.instances.githubClient.ignoreExceptions",
                () -> "org.springframework.web.client.HttpClientErrorException,java.net.SocketTimeoutException");
    }

    @Test
    void shouldRetryOn5xxAndSucceed() {
        String scenario = "RetryOn5xx_Succeed_" + System.currentTimeMillis();

        wireMock.stubFor(get(urlPathEqualTo("/repos/owner/repo"))
                .inScenario(scenario)
                .whenScenarioStateIs("Started")
                .willReturn(aResponse().withStatus(500))
                .willSetStateTo("FirstFail"));

        wireMock.stubFor(get(urlPathEqualTo("/repos/owner/repo"))
                .inScenario(scenario)
                .whenScenarioStateIs("FirstFail")
                .willReturn(aResponse().withStatus(500))
                .willSetStateTo("SecondFail"));

        wireMock.stubFor(get(urlPathEqualTo("/repos/owner/repo"))
                .inScenario(scenario)
                .whenScenarioStateIs("SecondFail")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"updated_at\":\"2025-01-01T00:00:00Z\"}")));

        Timestamp result = gitHubClient.fetchLastUpdated("https://github.com/owner/repo");

        await().atMost(2, TimeUnit.SECONDS)
                .untilAsserted(() -> wireMock.verify(3, getRequestedFor(urlPathEqualTo("/repos/owner/repo"))));

        assertThat(result).isNotNull();
    }

    @Test
    void shouldNotRetryOn4xx() {
        wireMock.stubFor(
                get(urlPathEqualTo("/repos/owner/repo")).willReturn(aResponse().withStatus(400)));

        Timestamp result = gitHubClient.fetchLastUpdated("https://github.com/owner/repo");

        assertThat(result).isNull();
        wireMock.verify(1, getRequestedFor(urlPathEqualTo("/repos/owner/repo")));
    }

    @Test
    void shouldRespectConstantBackoff() {
        String scenario = "BackoffTest_" + System.currentTimeMillis();

        wireMock.stubFor(get(urlPathEqualTo("/repos/owner/repo"))
                .inScenario(scenario)
                .whenScenarioStateIs("Started")
                .willReturn(aResponse().withStatus(500))
                .willSetStateTo("FailedOnce"));

        wireMock.stubFor(get(urlPathEqualTo("/repos/owner/repo"))
                .inScenario(scenario)
                .whenScenarioStateIs("FailedOnce")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"updated_at\":\"2025-01-01T00:00:00Z\"}")));

        long start = System.currentTimeMillis();
        Timestamp result = gitHubClient.fetchLastUpdated("https://github.com/owner/repo");
        long duration = System.currentTimeMillis() - start;

        await().atMost(2, TimeUnit.SECONDS)
                .untilAsserted(() -> wireMock.verify(2, getRequestedFor(urlPathEqualTo("/repos/owner/repo"))));

        assertThat(duration).isGreaterThanOrEqualTo(100);
        assertThat(result).isNotNull();
    }
}

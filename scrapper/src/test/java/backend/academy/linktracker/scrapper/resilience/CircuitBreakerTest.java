package backend.academy.linktracker.scrapper.resilience;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.annotation.DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD;

import backend.academy.linktracker.scrapper.IntegrationTestBase;
import backend.academy.linktracker.scrapper.client.LinkChecker;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@DirtiesContext(classMode = AFTER_EACH_TEST_METHOD)
class CircuitBreakerTest extends IntegrationTestBase {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @Autowired
    private LinkChecker gitHubClient;

    @Autowired
    private CircuitBreaker githubCircuitBreaker;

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
        registry.add("resilience4j.circuitbreaker.instances.githubClient.slidingWindowSize", () -> "5");
        registry.add("resilience4j.circuitbreaker.instances.githubClient.minimumNumberOfCalls", () -> "3");
        registry.add("resilience4j.circuitbreaker.instances.githubClient.failureRateThreshold", () -> "50");
        registry.add("resilience4j.circuitbreaker.instances.githubClient.waitDurationInOpenState", () -> "2s");
        registry.add(
                "resilience4j.circuitbreaker.instances.githubClient.permittedNumberOfCallsInHalfOpenState", () -> "2");
    }

    @Test
    void shouldTransitionToOpenThenHalfOpenThenClosed() throws InterruptedException {
        String errorScenario = "CB_Open_" + System.currentTimeMillis();
        wireMock.stubFor(get(urlPathEqualTo("/repos/owner/repo"))
                .inScenario(errorScenario)
                .whenScenarioStateIs("Started")
                .willReturn(aResponse().withStatus(500)));

        for (int i = 0; i < 5; i++) {
            gitHubClient.fetchLastUpdated("https://github.com/owner/repo");
        }

        await().atMost(Duration.ofSeconds(3))
                .pollInterval(Duration.ofMillis(50))
                .until(() -> githubCircuitBreaker.getState() == CircuitBreaker.State.OPEN);
        assertThat(githubCircuitBreaker.getState()).isEqualTo(CircuitBreaker.State.OPEN);

        Thread.sleep(2100);
        wireMock.resetMappings();

        String successScenario = "CB_Closed_" + System.currentTimeMillis();
        wireMock.stubFor(get(urlPathEqualTo("/repos/owner/repo"))
                .inScenario(successScenario)
                .whenScenarioStateIs("Started")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"updated_at\":\"2025-01-01T00:00:00Z\"}")));

        for (int i = 0; i < 2; i++) {
            gitHubClient.fetchLastUpdated("https://github.com/owner/repo");
        }

        await().atMost(Duration.ofSeconds(2))
                .until(() -> githubCircuitBreaker.getState() == CircuitBreaker.State.CLOSED);
        assertThat(githubCircuitBreaker.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
    }

    @Test
    void shouldStayOpenAfterFailedHalfOpenCalls() throws InterruptedException {
        String firstScenario = "CB_StayOpen_First_" + System.currentTimeMillis();
        wireMock.stubFor(get(urlPathEqualTo("/repos/owner/repo"))
                .inScenario(firstScenario)
                .whenScenarioStateIs("Started")
                .willReturn(aResponse().withStatus(500)));

        for (int i = 0; i < 5; i++) {
            gitHubClient.fetchLastUpdated("https://github.com/owner/repo");
        }

        await().atMost(Duration.ofSeconds(3)).until(() -> githubCircuitBreaker.getState() == CircuitBreaker.State.OPEN);

        Thread.sleep(2100);
        wireMock.resetMappings();

        String secondScenario = "CB_StayOpen_Second_" + System.currentTimeMillis();
        wireMock.stubFor(get(urlPathEqualTo("/repos/owner/repo"))
                .inScenario(secondScenario)
                .whenScenarioStateIs("Started")
                .willReturn(aResponse().withStatus(500)));

        for (int i = 0; i < 2; i++) {
            gitHubClient.fetchLastUpdated("https://github.com/owner/repo");
        }

        await().atMost(Duration.ofSeconds(2)).until(() -> githubCircuitBreaker.getState() == CircuitBreaker.State.OPEN);
        assertThat(githubCircuitBreaker.getState()).isEqualTo(CircuitBreaker.State.OPEN);
    }
}

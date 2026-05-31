package backend.academy.linktracker.scrapper.resilience;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.scrapper.IntegrationTestBase;
import backend.academy.linktracker.scrapper.client.LinkChecker;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import java.sql.Timestamp;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TimeoutTest extends IntegrationTestBase {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @Autowired
    @Qualifier("resilientGitHubClient")
    private LinkChecker gitHubClient;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("app.github.base-url", wireMock::baseUrl);
        registry.add("app.github.token", () -> "fake");
        registry.add("app.resilience.timeout.github", () -> "1s");
        registry.add(
                "resilience4j.retry.instances.githubClient.ignoreExceptions", () -> "java.net.SocketTimeoutException");
        registry.add(
                "resilience4j.retry.instances.githubClient.retryExceptions",
                () -> "org.springframework.web.client.HttpServerErrorException");
    }

    @Test
    void shouldFailWithTimeoutWhenServerIsSlow() {
        wireMock.stubFor(get(urlPathEqualTo("/repos/owner/repo"))
                .willReturn(aResponse()
                        .withFixedDelay(2000)
                        .withStatus(200)
                        .withBody("{\"updated_at\":\"2025-01-01T00:00:00Z\"}")));

        long start = System.currentTimeMillis();
        Timestamp result = gitHubClient.fetchLastUpdated("https://github.com/owner/repo");
        long duration = System.currentTimeMillis() - start;

        assertThat(result).isNull();
        assertThat(duration).isLessThan(2000);
    }
}

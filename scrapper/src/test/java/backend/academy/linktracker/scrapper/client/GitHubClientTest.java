//package backend.academy.linktracker.scrapper.client;
//
//import static com.github.tomakehurst.wiremock.client.WireMock.*;
//import static org.assertj.core.api.Assertions.assertThat;
//
//import backend.academy.linktracker.scrapper.properties.GithubProperties;
//import java.time.OffsetDateTime;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
//import org.springframework.test.context.TestPropertySource;
//import org.springframework.web.client.RestClient;
//
//@SpringBootTest
//@AutoConfigureWireMock(port = 0)
//@TestPropertySource(properties = {
//    "app.github.token=fake-token"
//})
//class GitHubClientTest {
//
//    private GitHubClient gitHubClient;
//
//    @BeforeEach
//    void setUp() {
//        GithubProperties props = new GithubProperties();
//        props.setToken("fake-token");
//        // Создаём клиент с WireMock портом
//        gitHubClient = new GitHubClient(props, RestClient.builder().baseUrl("http://localhost:" + wireMockPort).build());
//    }
//
//    @Test
//    void fetchLastUpdated_shouldReturnDateWhen200() {
//        stubFor(get(urlEqualTo("/repos/owner/repo"))
//            .willReturn(aResponse()
//                .withStatus(200)
//                .withHeader("Content-Type", "application/json")
//                .withBody("{\"updated_at\": \"2025-03-14T12:00:00Z\"}")));
//
//        OffsetDateTime result = gitHubClient.fetchLastUpdated("https://github.com/owner/repo");
//
//        assertThat(result).isEqualTo(OffsetDateTime.parse("2025-03-14T12:00:00Z"));
//    }
//
//    @Test
//    void fetchLastUpdated_shouldReturnNullWhen404() {
//        stubFor(get(urlEqualTo("/repos/owner/repo"))
//            .willReturn(aResponse().withStatus(404)));
//
//        OffsetDateTime result = gitHubClient.fetchLastUpdated("https://github.com/owner/repo");
//
//        assertThat(result).isNull();
//    }
//
//    @Test
//    void fetchLastUpdated_shouldReturnNullWhenInvalidJson() {
//        stubFor(get(urlEqualTo("/repos/owner/repo"))
//            .willReturn(aResponse()
//                .withStatus(200)
//                .withHeader("Content-Type", "application/json")
//                .withBody("invalid")));
//
//        OffsetDateTime result = gitHubClient.fetchLastUpdated("https://github.com/owner/repo");
//
//        assertThat(result).isNull();
//    }
//
//    @Test
//    void supports_shouldReturnTrueForValidGitHubUrl() {
//        assertThat(gitHubClient.supports("https://github.com/owner/repo")).isTrue();
//        assertThat(gitHubClient.supports("https://github.com/owner/repo/")).isTrue();
//        assertThat(gitHubClient.supports("https://gitlab.com/owner/repo")).isFalse();
//    }
//}

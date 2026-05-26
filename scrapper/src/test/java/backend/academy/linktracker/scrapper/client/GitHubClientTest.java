package backend.academy.linktracker.scrapper.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.dto.response.GitHubRepositoryResponse;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

@ExtendWith(MockitoExtension.class)
class GitHubClientTest {

    @Mock
    private RestClient restClient;

    @Mock
    private RestClient.RequestHeadersUriSpec requestUriSpec;

    @Mock
    private RestClient.ResponseSpec responseSpec;

    private GitHubClient gitHubClient;

    @BeforeEach
    void setUp() throws Exception {
        // ARRANGE
        GithubProperties props = new GithubProperties();
        props.setToken("fake-token");
        // Добавлен аргумент timeout
        gitHubClient = new GitHubClient(props, Duration.ofSeconds(5));
        java.lang.reflect.Field field = GitHubClient.class.getDeclaredField("restClient");
        field.setAccessible(true);
        field.set(gitHubClient, restClient);
    }

    @Test
    void fetchLastUpdatedShouldReturnDateWhen200() {
        // ARRANGE
        Timestamp expected = Timestamp.from(Instant.parse("2025-03-14T12:00:00Z"));
        GitHubRepositoryResponse response = mock(GitHubRepositoryResponse.class);
        when(response.updatedAt()).thenReturn(expected);
        when(restClient.get()).thenReturn(requestUriSpec);
        when(requestUriSpec.uri("/repos/{owner}/{repo}", "owner", "repo")).thenReturn(requestUriSpec);
        when(requestUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(GitHubRepositoryResponse.class)).thenReturn(response);

        // ACT
        Timestamp result = gitHubClient.fetchLastUpdated("https://github.com/owner/repo");

        // ASSERT
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void fetchLastUpdatedShouldReturnNullWhen404() {
        // ARRANGE
        when(restClient.get()).thenReturn(requestUriSpec);
        when(requestUriSpec.uri("/repos/{owner}/{repo}", "owner", "repo")).thenReturn(requestUriSpec);
        when(requestUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(GitHubRepositoryResponse.class)).thenReturn(null);

        // ACT
        Timestamp result = gitHubClient.fetchLastUpdated("https://github.com/owner/repo");

        // ASSERT
        assertThat(result).isNull();
    }

    @Test
    void fetchLastUpdatedShouldReturnNullWhenInvalidUrl() {
        // ACT
        Timestamp result = gitHubClient.fetchLastUpdated("https://invalid.com/owner/repo");

        // ASSERT
        assertThat(result).isNull();
    }

    @Test
    void supportsShouldReturnTrueForValidGitHubUrl() {
        // ARRANGE
        String validUrl1 = "https://github.com/owner/repo";
        String validUrl2 = "https://github.com/owner/repo/";
        String invalidUrl = "https://gitlab.com/owner/repo";

        // ACT
        boolean result1 = gitHubClient.supports(validUrl1);
        boolean result2 = gitHubClient.supports(validUrl2);
        boolean result3 = gitHubClient.supports(invalidUrl);

        // ASSERT
        assertThat(result1).isTrue();
        assertThat(result2).isTrue();
        assertThat(result3).isFalse();
    }
}

package backend.academy.linktracker.scrapper.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import backend.academy.linktracker.scrapper.dto.response.GitHubRepositoryResponse;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import java.sql.Timestamp;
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
        GithubProperties props = new GithubProperties();
        props.setToken("fake-token");
        gitHubClient = new GitHubClient(props);
        java.lang.reflect.Field field = GitHubClient.class.getDeclaredField("restClient");
        field.setAccessible(true);
        field.set(gitHubClient, restClient);
    }

    @Test
    void fetchLastUpdated_shouldReturnDateWhen200() {
        Timestamp expected = Timestamp.from(Instant.parse("2025-03-14T12:00:00Z"));
        GitHubRepositoryResponse response = mock(GitHubRepositoryResponse.class);
        when(response.updatedAt()).thenReturn(expected);

        when(restClient.get()).thenReturn(requestUriSpec);
        when(requestUriSpec.uri("/repos/{owner}/{repo}", "owner", "repo")).thenReturn(requestUriSpec);
        when(requestUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(GitHubRepositoryResponse.class)).thenReturn(response);

        Timestamp result = gitHubClient.fetchLastUpdated("https://github.com/owner/repo");

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void fetchLastUpdated_shouldReturnNullWhen404() {
        when(restClient.get()).thenReturn(requestUriSpec);
        when(requestUriSpec.uri("/repos/{owner}/{repo}", "owner", "repo")).thenReturn(requestUriSpec);
        when(requestUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(GitHubRepositoryResponse.class)).thenReturn(null);

        Timestamp result = gitHubClient.fetchLastUpdated("https://github.com/owner/repo");

        assertThat(result).isNull();
    }

    @Test
    void fetchLastUpdated_shouldReturnNullWhenInvalidUrl() {
        Timestamp result = gitHubClient.fetchLastUpdated("https://invalid.com/owner/repo");
        assertThat(result).isNull();
    }

    @Test
    void supports_shouldReturnTrueForValidGitHubUrl() {
        assertThat(gitHubClient.supports("https://github.com/owner/repo")).isTrue();
        assertThat(gitHubClient.supports("https://github.com/owner/repo/")).isTrue();
        assertThat(gitHubClient.supports("https://gitlab.com/owner/repo")).isFalse();
    }
}

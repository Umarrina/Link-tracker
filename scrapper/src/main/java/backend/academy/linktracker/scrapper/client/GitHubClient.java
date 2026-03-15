package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.response.GitHubRepositoryResponse;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import java.time.OffsetDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class GitHubClient implements LinkChecker {
    private static final Pattern GITHUB_PATTERN = Pattern.compile("https?://github\\.com/([^/]+)/([^/]+)/?");
    private final RestClient restClient;
    private final GithubProperties properties;

    public GitHubClient(GithubProperties properties) {
        this.properties = properties;
        this.restClient = RestClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader("Authorization", "token " + properties.getToken())
                .build();
    }

    public OffsetDateTime fetchLastUpdated(String url) {
        Matcher matcher = GITHUB_PATTERN.matcher(url);
        if (!matcher.matches()) {
            return null;
        }
        String owner = matcher.group(1);
        String repo = matcher.group(2);
        GitHubRepositoryResponse response = restClient
                .get()
                .uri("/repos/{owner}/{repo}", owner, repo)
                .retrieve()
                .body(GitHubRepositoryResponse.class);
        return response != null ? response.updatedAt() : null;
    }

    public boolean supports(String url) {
        return GITHUB_PATTERN.matcher(url).matches();
    }
}

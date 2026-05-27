package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.response.GitHubRepositoryResponse;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import java.net.URI;
import java.net.URISyntaxException;
import java.sql.Timestamp;
import java.time.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class GitHubClient implements LinkChecker {

    private final RestClient restClient;
    private final Logger log = LoggerFactory.getLogger(GitHubClient.class);

    public GitHubClient(GithubProperties properties, @Value("${app.resilience.timeout.github:5s}") Duration timeout) {
        String token = properties.getToken();

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout((int) timeout.toMillis());
        factory.setReadTimeout((int) timeout.toMillis());
        this.restClient = RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultHeader("Authorization", "Bearer " + token)
                .requestFactory(factory)
                .build();
    }

    @Override
    public Timestamp fetchLastUpdated(String url) {
        String owner;
        String repo;
        try {
            URI uri = new URI(url);
            if (!"github.com".equals(uri.getHost())) {
                log.warn("Not a GitHub URL: {}", url);
                return null;
            }
            String path = uri.getPath();
            String[] parts = path.split("/");
            if (parts.length < 3) {
                log.warn("Invalid GitHub URL path: {}", url);
                return null;
            }
            owner = parts[1];
            repo = parts[2];
        } catch (URISyntaxException e) {
            log.warn("Invalid URL: {}", url, e);
            return null;
        }
        try {
            GitHubRepositoryResponse response = restClient
                    .get()
                    .uri("/repos/{owner}/{repo}", owner, repo)
                    .retrieve()
                    .body(GitHubRepositoryResponse.class);
            if (response == null || response.updatedAt() == null) {
                log.warn("GitHub API returned empty response for {}/{}", owner, repo);
                return null;
            }
            return response.updatedAt();
        } catch (Exception e) {
            log.error("Error fetching GitHub repository {}/{}", owner, repo, e);
            return null;
        }
    }

    @Override
    public boolean supports(String url) {
        try {
            URI uri = new URI(url);
            return "github.com".equals(uri.getHost());
        } catch (URISyntaxException e) {
            return false;
        }
    }
}

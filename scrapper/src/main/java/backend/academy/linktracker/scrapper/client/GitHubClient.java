package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.response.GitHubRepositoryResponse;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import java.time.OffsetDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class GitHubClient implements LinkChecker {
    private Pattern githubPattern;
    private final RestClient restClient;
    private GithubProperties properties;
    private final Logger log = LoggerFactory.getLogger(GitHubClient.class);

    public GitHubClient(GithubProperties properties) {
        String token = properties.getToken();

        // 🔥 ДОБАВЬТЕ ЭТИ ЛОГИ:
        if (token == null) {
            log.error("❌ GITHUB_TOKEN is NULL");
        } else if (token.isBlank()) {
            log.error("❌ GITHUB_TOKEN is EMPTY/BLANK");
        } else {
            log.info("✅ Token loaded: length={}, starts='{}'", token.length(), token.substring(0, 6));
            // Проверка на лишние пробелы/символы
            if (token.contains(" ") || token.contains("\n") || token.contains("\r")) {
                log.warn("⚠️ Token contains whitespace characters!");
            }
        }

        if (token == null || token.isBlank()) {
            log.error("🚫 GITHUB TOKEN IS MISSING - API calls will fail!");
        }

        this.githubPattern = Pattern.compile(properties.getUrlPattern());
        this.restClient = RestClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultHeader("Authorization", "Bearer " + token)
                .build();
    }

    public OffsetDateTime fetchLastUpdated(String url) {
        Matcher matcher = githubPattern.matcher(url);
        if (!matcher.matches()) {
            log.warn("GitHub URL does not match pattern: {}", url);
            return null;
        }
        String owner = matcher.group(1);
        String repo = matcher.group(2);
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

    public boolean supports(String url) {
        return githubPattern.matcher(url).matches();
    }
}

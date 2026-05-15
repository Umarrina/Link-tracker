package backend.academy.linktracker.scrapper.updater;

import backend.academy.linktracker.scrapper.model.UpdateEvent;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClient;

public class GitHubUpdateFetcher implements LinkUpdateFetcher {
    private final Pattern githubPattern;
    private final RestClient restClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final Logger log = LoggerFactory.getLogger(GitHubUpdateFetcher.class);

    public GitHubUpdateFetcher(GithubProperties properties) {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader("Authorization", "token " + properties.getToken())
                .build();
        this.githubPattern = Pattern.compile(properties.getUrlPattern());
    }

    @Override
    public boolean supports(String url) {
        return githubPattern.matcher(url).matches();
    }

    @Override
    public List<UpdateEvent> fetchUpdates(String url, Timestamp since) {
        Matcher matcher = githubPattern.matcher(url);
        if (!matcher.matches()) return List.of();
        String owner = matcher.group(1);
        String repo = matcher.group(2);

        List<UpdateEvent> events = new ArrayList<>();
        events.addAll(fetchIssues(owner, repo, since));
        events.addAll(fetchPullRequests(owner, repo, since));
        return events;
    }

    private List<UpdateEvent> fetchIssues(String owner, String repo, Timestamp since) {
        String url = String.format("/repos/%s/%s/issues?state=all&since=%s", owner, repo, since.toString());
        return fetchAndMap(url, "issue");
    }

    private List<UpdateEvent> fetchPullRequests(String owner, String repo, Timestamp since) {
        String url = String.format("/repos/%s/%s/pulls?state=all&since=%s", owner, repo, since.toString());
        return fetchAndMap(url, "pr");
    }

    private List<UpdateEvent> fetchAndMap(String url, String type) {
        try {
            String json = restClient.get().uri(url).retrieve().body(String.class);
            JsonNode root = objectMapper.readTree(json);
            if (!root.isArray()) {
                return List.of();
            }
            List<UpdateEvent> events = new ArrayList<>();
            for (JsonNode item : root) {
                String title = item.get("title").asText();
                String author = item.get("user").get("login").asText();
                String createdAtStr = item.get("created_at").asText();
                Timestamp createdAt = Timestamp.from(Instant.parse(createdAtStr));
                String body = item.has("body") && !item.get("body").isNull()
                        ? item.get("body").asText()
                        : "";
                String preview = body.length() > 200 ? body.substring(0, 200) : body;
                events.add(new UpdateEvent(title, author, createdAt, preview, type));
            }
            return events;
        } catch (Exception e) {
            log.error("Failed to fetch updates from {}", url, e);
            return List.of();
        }
    }
}

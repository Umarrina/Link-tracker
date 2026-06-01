package backend.academy.linktracker.scrapper.updater;

import backend.academy.linktracker.scrapper.model.UpdateEvent;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import backend.academy.linktracker.scrapper.scheduler.SchedulerProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.URISyntaxException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClient;

public class GitHubUpdateFetcher implements LinkUpdateFetcher {

    private static final Logger log = LoggerFactory.getLogger(GitHubUpdateFetcher.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final int previewMaxLength;

    public GitHubUpdateFetcher(
        GithubProperties properties, ObjectMapper objectMapper, SchedulerProperties schedulerProperties) {
        this.restClient = RestClient.builder()
            .baseUrl(properties.getBaseUrl())
            .defaultHeader("Authorization", "token " + properties.getToken())
            .build();
        this.objectMapper = objectMapper;
        this.previewMaxLength = schedulerProperties.getPreviewMaxLength();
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

    @Override
    public List<UpdateEvent> fetchUpdates(String url, Timestamp since) {
        String owner;
        String repo;
        try {
            URI uri = new URI(url);
            String path = uri.getPath();
            String[] parts = path.split("/");
            if (parts.length < 3) {
                return List.of();
            }
            owner = parts[1];
            repo = parts[2];
        } catch (URISyntaxException e) {
            return List.of();
        }

        List<UpdateEvent> events = new ArrayList<>();
        events.addAll(fetchIssues(owner, repo, since));
        events.addAll(fetchPullRequests(owner, repo, since));
        return events;
    }

    private List<UpdateEvent> fetchIssues(String owner, String repo, Timestamp since) {
        String sinceIso = since.toInstant().toString();
        String url = String.format("/repos/%s/%s/issues?state=all&since=%s", owner, repo, sinceIso);
        return fetchAndMap(url, "issue", since);
    }

    private List<UpdateEvent> fetchPullRequests(String owner, String repo, Timestamp since) {
        String sinceIso = since.toInstant().toString();
        String url = String.format("/repos/%s/%s/pulls?state=all&since=%s", owner, repo, sinceIso);
        return fetchAndMap(url, "pr", since);
    }

    private List<UpdateEvent> fetchAndMap(String url, String type, Timestamp since) {
        try {
            String json = restClient.get().uri(url).retrieve().body(String.class);
            JsonNode root = objectMapper.readTree(json);
            if (!root.isArray()) {
                return List.of();
            }
            List<UpdateEvent> events = new ArrayList<>();
            for (JsonNode item : root) {
                String createdAtStr = item.get("created_at").asText();
                Timestamp createdAt = Timestamp.from(Instant.parse(createdAtStr));
                if (createdAt.after(since)) {
                    String title = item.get("title").asText();
                    String author = item.get("user").get("login").asText();
                    String body = item.has("body") && !item.get("body").isNull()
                        ? item.get("body").asText()
                        : "";
                    String preview = body.length() > previewMaxLength ? body.substring(0, previewMaxLength) : body;
                    events.add(new UpdateEvent(title, author, createdAt, preview, type));
                }
            }
            return events;
        } catch (Exception e) {
            log.error("Failed to fetch updates from {}", url, e);
            return List.of();
        }
    }
}

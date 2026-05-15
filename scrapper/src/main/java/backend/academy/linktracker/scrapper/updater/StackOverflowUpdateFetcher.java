package backend.academy.linktracker.scrapper.updater;

import backend.academy.linktracker.scrapper.scheduler.SchedulerProperties;
import backend.academy.linktracker.scrapper.model.UpdateEvent;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

public class StackOverflowUpdateFetcher implements LinkUpdateFetcher {

    private final Pattern soPattern;
    private final RestClient restClient;
    private final StackoverflowProperties properties;
    private final ObjectMapper objectMapper;
    private final int previewMaxLength;

    public StackOverflowUpdateFetcher(StackoverflowProperties properties,
                                      ObjectMapper objectMapper,
                                      SchedulerProperties schedulerProperties) {
        this.soPattern = Pattern.compile(properties.getUrlPattern());
        this.properties = properties;
        this.restClient = RestClient.builder()
            .baseUrl(properties.getBaseUrl())
            .build();
        this.objectMapper = objectMapper;
        this.previewMaxLength = schedulerProperties.getPreviewMaxLength();
    }

    @Override
    public boolean supports(String url) {
        return soPattern.matcher(url).matches();
    }

    @Override
    public List<UpdateEvent> fetchUpdates(String url, Timestamp since) {
        Matcher matcher = soPattern.matcher(url);
        if (!matcher.matches()) return List.of();
        String questionId = matcher.group(1);
        List<UpdateEvent> events = new ArrayList<>();
        events.addAll(fetchAnswers(questionId, since));
        events.addAll(fetchComments(questionId, since));
        return events;
    }

    private List<UpdateEvent> fetchAnswers(String questionId, Timestamp since) {
        String url = String.format(
            "/questions/%s/answers?site=stackoverflow&order=desc&sort=creation&filter=withbody", questionId);
        url += "&key=" + properties.getKey() + "&access_token=" + properties.getAccessToken();
        try {
            String json = restClient.get().uri(url).retrieve().body(String.class);
            JsonNode root = objectMapper.readTree(json);
            JsonNode items = root.get("items");
            List<UpdateEvent> events = new ArrayList<>();
            for (JsonNode item : items) {
                long creationDate = item.get("creation_date").asLong();
                Timestamp createdAt = Timestamp.from(Instant.ofEpochSecond(creationDate));
                if (createdAt.after(since)) {
                    String body = item.has("body") ? item.get("body").asText() : "";
                    String preview = body.length() > previewMaxLength
                        ? body.substring(0, previewMaxLength)
                        : body;
                    events.add(new UpdateEvent(
                        "Answer to question " + questionId,
                        item.get("owner").get("display_name").asText(),
                        createdAt,
                        preview,
                        "answer"));
                }
            }
            return events;
        } catch (RestClientResponseException | java.io.IOException e) {
            return List.of();
        }
    }

    private List<UpdateEvent> fetchComments(String questionId, Timestamp since) {
        String url = String.format("/questions/%s/comments?site=stackoverflow&order=desc&sort=creation", questionId);
        url += "&key=" + properties.getKey() + "&access_token=" + properties.getAccessToken();
        try {
            JsonNode response = restClient.get().uri(url).retrieve().body(JsonNode.class);
            List<UpdateEvent> events = new ArrayList<>();
            for (JsonNode item : response.get("items")) {
                long creationDate = item.get("creation_date").asLong();
                Timestamp createdAt = Timestamp.from(Instant.ofEpochSecond(creationDate));
                if (createdAt.after(since)) {
                    String body = item.has("body") ? item.get("body").asText() : "";
                    String preview = body.length() > previewMaxLength
                        ? body.substring(0, previewMaxLength)
                        : body;
                    events.add(new UpdateEvent(
                        "Comment on question " + questionId,
                        item.get("owner").get("display_name").asText(),
                        createdAt,
                        preview,
                        "comment"));
                }
            }
            return events;
        } catch (RestClientResponseException e) {
            return List.of();
        }
    }
}

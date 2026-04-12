package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.model.UpdateEvent;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StackOverflowUpdateFetcher implements LinkUpdateFetcher {
    private static final Pattern SO_PATTERN = Pattern.compile("https?://stackoverflow\\.com/questions/(\\d+)/?");
    private final RestClient restClient;
    private final StackoverflowProperties properties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public StackOverflowUpdateFetcher(StackoverflowProperties properties) {
        this.properties = properties;
        this.restClient = RestClient.builder()
            .baseUrl("https://api.stackexchange.com/2.3")
            .build();
    }

    @Override
    public boolean supports(String url) {
        return SO_PATTERN.matcher(url).matches();
    }

    @Override
    public List<UpdateEvent> fetchUpdates(String url, Timestamp since) {
        Matcher matcher = SO_PATTERN.matcher(url);
        if (!matcher.matches()) return List.of();
        String questionId = matcher.group(1);
        List<UpdateEvent> events = new ArrayList<>();
        events.addAll(fetchAnswers(questionId, since));
        events.addAll(fetchComments(questionId, since));
        return events;
    }

    private List<UpdateEvent> fetchAnswers(String questionId, Timestamp since) {
        String url = String.format("/questions/%s/answers?site=stackoverflow&order=desc&sort=creation&filter=withbody",
            questionId);
        url += "&key=" + properties.getKey() + "&access_token=" + properties.getAccessToken();
        try {
            String json = restClient.get().uri(url).retrieve().body(String.class);
            JsonNode root = objectMapper.readTree(json);
            JsonNode items = root.get("items");
            List<UpdateEvent> events = new ArrayList<>();
            for (JsonNode item : items.get("items")) {
                long creationDate = item.get("creation_date").asLong();
                Timestamp createdAt = Timestamp.from(Instant.ofEpochSecond(creationDate));
                if (createdAt.after(since)) {
                    String body = item.has("body") ? item.get("body").asText() : "";
                    String preview = body.length() > 200 ? body.substring(0, 200) : body;
                    events.add(new UpdateEvent(
                        "Answer to question " + questionId,
                        item.get("owner").get("display_name").asText(),
                        createdAt,
                        preview,
                        "answer"
                    ));
                }
            }
            return events;
        } catch (RestClientResponseException e) {
            return List.of();
        } catch (JsonMappingException e) {
            throw new RuntimeException(e);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    private List<UpdateEvent> fetchComments(String questionId, Timestamp since) {
        String url = String.format("/questions/%s/comments?site=stackoverflow&order=desc&sort=creation",
            questionId);
        url += "&key=" + properties.getKey() + "&access_token=" + properties.getAccessToken();
        try {
            JsonNode response = restClient.get().uri(url).retrieve().body(JsonNode.class);
            List<UpdateEvent> events = new ArrayList<>();
            for (JsonNode item : response.get("items")) {
                long creationDate = item.get("creation_date").asLong();
                Timestamp createdAt = Timestamp.from(Instant.ofEpochSecond(creationDate));
                if (createdAt.after(since)) {
                    String body = item.has("body") ? item.get("body").asText() : "";
                    String preview = body.length() > 200 ? body.substring(0, 200) : body;
                    events.add(new UpdateEvent(
                        "Comment on question " + questionId,
                        item.get("owner").get("display_name").asText(),
                        createdAt,
                        preview,
                        "comment"
                    ));
                }
            }
            return events;
        } catch (RestClientResponseException e) {
            return List.of();
        }
    }
}

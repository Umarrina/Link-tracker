package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.response.StackOverflowQuestionResponse;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class StackOverflowClient implements LinkChecker {
    private static Pattern soPattern = Pattern.compile("https?://stackoverflow\\.com/questions/(\\d+)/?");
    private final RestClient restClient;
    private final StackoverflowProperties properties;

    private final Logger log = LoggerFactory.getLogger(StackOverflowClient.class);

    public StackOverflowClient(StackoverflowProperties properties) {
        this.properties = properties;
        this.soPattern = Pattern.compile(properties.getUrlPattern());
        this.restClient = RestClient.builder().baseUrl(properties.getBaseUrl()).build();
    }

    public OffsetDateTime fetchLastUpdated(String url) {
        Matcher matcher = soPattern.matcher(url);
        if (!matcher.matches()) {
            log.warn("StackOverflow URL does not match pattern: {}", url);
            return null;
        }
        String questionId = matcher.group(1);
        try {
            StackOverflowQuestionResponse response = restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                    .path("/questions/{id}")
                    .queryParam("site", "stackoverflow")
                    .queryParam("key", properties.getKey())
                    .queryParam("access_token", properties.getAccessToken())
                    .build(questionId))
                .retrieve()
                .body(StackOverflowQuestionResponse.class);

            if (response == null || response.items() == null || response.items().isEmpty()) {
                log.warn("No data for StackOverflow question {}", questionId);
                return null;
            }
            long timestamp = response.items().get(0).lastActivityDate();
            return OffsetDateTime.ofInstant(Instant.ofEpochSecond(timestamp), ZoneOffset.UTC);
        } catch (Exception e) {
            log.error("Error fetching StackOverflow question {}", questionId, e);
            return null;
        }
    }

    public boolean supports(String url) {
        return soPattern.matcher(url).matches();
    }
}

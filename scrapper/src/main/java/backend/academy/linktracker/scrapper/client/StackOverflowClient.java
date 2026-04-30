package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.response.StackOverflowQuestionResponse;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import java.time.OffsetDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class StackOverflowClient implements LinkChecker {
    private static Pattern soPattern = Pattern.compile("https?://stackoverflow\\.com/questions/(\\d+)/?");
    private final RestClient restClient;
    private final StackoverflowProperties properties;

    public StackOverflowClient(StackoverflowProperties properties) {
        this.properties = properties;
        this.soPattern = Pattern.compile(properties.getUrlPattern());
        this.restClient = RestClient.builder().baseUrl(properties.getBaseUrl()).build();
    }

    public OffsetDateTime fetchLastUpdated(String url) {
        Matcher matcher = soPattern.matcher(url);
        if (!matcher.matches()) {
            return null;
        }
        String questionId = matcher.group(1);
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
        return new StackOverflowQuestionResponseWrapper(response)
                .getLastActivityDate()
                .orElse(null);
    }

    public boolean supports(String url) {
        return soPattern.matcher(url).matches();
    }
}

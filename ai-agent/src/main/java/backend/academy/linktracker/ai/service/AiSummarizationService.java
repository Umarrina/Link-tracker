package backend.academy.linktracker.ai.service;

import backend.academy.linktracker.ai.config.AiAgentProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@ConditionalOnProperty(name = "ai-agent.summarization.type", havingValue = "ai")
public class AiSummarizationService implements SummarizationService {
    private final AiAgentProperties properties;
    private final RestTemplate restTemplate = new RestTemplate();

    public AiSummarizationService(AiAgentProperties properties) {
        this.properties = properties;
    }

    @Override
    public String summarize(String originalText) {
        if (originalText.length() <= properties.getSummarization().getThreshold()) {
            return originalText;
        }
        try {
            String apiUrl = properties.getSummarization().getAi().getApiUrl();
            String token = properties.getSummarization().getAi().getApiToken();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (token != null && !token.isEmpty()) {
                headers.set("Authorization", "Bearer " + token);
            }
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("inputs", originalText);
            HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);
            var response = restTemplate.postForObject(apiUrl, entity, List.class);
            if (response != null && !response.isEmpty()) {
                Map<String, String> first = (Map<String, String>) response.get(0);
                return first.getOrDefault("summary_text", originalText);
            }
        } catch (Exception e) {
            return originalText.substring(0, properties.getSummarization().getThreshold()) + "...";
        }
        return originalText;
    }
}

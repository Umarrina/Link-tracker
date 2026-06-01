package backend.academy.linktracker.ai.service;

import backend.academy.linktracker.ai.config.AiAgentProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@ConditionalOnProperty(name = "ai-agent.summarization.type", havingValue = "ai")
public class AiSummarizationService implements SummarizationService {
    private final AiAgentProperties properties;
    private final WebClient webClient;

    public AiSummarizationService(AiAgentProperties properties) {
        this.properties = properties;
        this.webClient = WebClient.builder()
                .baseUrl(properties.getSummarization().getAi().getApiUrl())
                .defaultHeader(
                        "Authorization",
                        "Bearer " + properties.getSummarization().getAi().getApiToken())
                .build();
    }

    @Override
    public String summarize(String originalText) {
        int threshold = properties.getSummarization().getThreshold();
        if (originalText.length() <= threshold) {
            return originalText;
        }
        try {
            HuggingFaceRequest request = new HuggingFaceRequest(originalText);
            HuggingFaceResponse[] response = webClient
                    .post()
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(HuggingFaceResponse[].class)
                    .block();
            if (response != null && response.length > 0 && response[0].getSummaryText() != null) {
                return response[0].getSummaryText();
            }
        } catch (Exception e) {
            return originalText.substring(0, threshold) + "...";
        }
        return originalText.substring(0, threshold) + "...";
    }

    private static class HuggingFaceRequest {
        private final String inputs;

        HuggingFaceRequest(String inputs) {
            this.inputs = inputs;
        }

        public String getInputs() {
            return inputs;
        }
    }

    private static class HuggingFaceResponse {
        @JsonProperty("summary_text")
        private String summaryText;

        public String getSummaryText() {
            return summaryText;
        }

        public void setSummaryText(String summaryText) {
            this.summaryText = summaryText;
        }
    }
}

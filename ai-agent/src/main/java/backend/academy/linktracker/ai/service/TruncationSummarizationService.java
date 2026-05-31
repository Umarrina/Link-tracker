package backend.academy.linktracker.ai.service;

import backend.academy.linktracker.ai.config.AiAgentProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "ai-agent.summarization.type", havingValue = "truncation", matchIfMissing = true)
public class TruncationSummarizationService implements SummarizationService {
    private final AiAgentProperties properties;

    public TruncationSummarizationService(AiAgentProperties properties) {
        this.properties = properties;
    }

    @Override
    public String summarize(String originalText) {
        int threshold = properties.getSummarization().getThreshold();
        if (originalText.length() <= threshold) {
            return originalText;
        }
        return originalText.substring(0, threshold) + "...";
    }
}

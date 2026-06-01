package backend.academy.linktracker.ai.service;

import backend.academy.linktracker.ai.config.AiAgentProperties;
import backend.academy.linktracker.ai.dto.Priority;
import org.springframework.stereotype.Service;

@Service
public class PrioritizationService {
    private final AiAgentProperties properties;

    public PrioritizationService(AiAgentProperties properties) {
        this.properties = properties;
    }

    public Priority determinePriority(String text) {
        if (text == null || text.isEmpty()) {
            return Priority.MEDIUM;
        }
        String lowerText = text.toLowerCase();
        for (String kw : properties.getPrioritization().getHighKeywords()) {
            if (lowerText.contains(kw.toLowerCase())) {
                return Priority.HIGH;
            }
        }
        for (String kw : properties.getPrioritization().getLowKeywords()) {
            if (lowerText.contains(kw.toLowerCase())) {
                return Priority.LOW;
            }
        }
        return Priority.MEDIUM;
    }
}

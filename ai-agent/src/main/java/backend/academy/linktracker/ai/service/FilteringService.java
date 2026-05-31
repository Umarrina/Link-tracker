package backend.academy.linktracker.ai.service;

import backend.academy.linktracker.ai.config.AiAgentProperties;
import backend.academy.linktracker.ai.dto.RawUpdate;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class FilteringService {
    private static final Logger log = LoggerFactory.getLogger(FilteringService.class);
    private final AiAgentProperties properties;

    public FilteringService(AiAgentProperties properties) {
        this.properties = properties;
    }

    public boolean shouldProcess(RawUpdate update) {
        if (update == null) {
            log.warn("Update is null, skipping");
            return false;
        }
        String text = update.getDescription();
        String author = update.getAuthor();

        for (String stopWord : properties.getFiltering().getStopWords()) {
            if (StringUtils.containsIgnoreCase(text, stopWord)) {
                log.debug("Update filtered due to stop word '{}': {}", stopWord, update.getId());
                return false;
            }
        }

        if (properties.getFiltering().getExcludedAuthors().contains(author)) {
            log.debug("Update filtered due to excluded author '{}': {}", author, update.getId());
            return false;
        }

        int minLength = properties.getFiltering().getMinLength();
        if (text.length() < minLength) {
            log.debug("Update filtered due to short length ({} < {}): {}", text.length(), minLength, update.getId());
            return false;
        }

        return true;
    }
}

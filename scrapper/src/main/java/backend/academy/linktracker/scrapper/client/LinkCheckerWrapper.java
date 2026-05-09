package backend.academy.linktracker.scrapper.client;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LinkCheckerWrapper {
    private final List<LinkChecker> linkCheckers;
    private final Logger log = LoggerFactory.getLogger(LinkCheckerWrapper.class);

    public LinkCheckerWrapper(List<LinkChecker> linkCheckers) {
        this.linkCheckers = linkCheckers;
    }

    public boolean isSupported(String url) {
        return linkCheckers.stream().anyMatch(checker -> checker.supports(url));
    }

    public Timestamp fetchLastUpdated(String url) {
        return linkCheckers.stream()
                .filter(checker -> checker.supports(url))
                .findFirst()
                .map(checker -> {
                    try {
                        return checker.fetchLastUpdated(url);
                    } catch (Exception e) {
                        log.error("Failed to fetch last updated for URL: {}", url, e);
                        return null;
                    }
                })
                .orElseGet(() -> {
                    log.warn("No LinkChecker supports URL: {}", url);
                    return null;
                });
    }

    public List<LinkChecker> getAll() {
        return linkCheckers;
    }
}

package backend.academy.linktracker.scrapper.client;

import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class LinkCheckerWrapper {
    private final List<LinkChecker> linkCheckers;

    public LinkCheckerWrapper(List<LinkChecker> linkCheckers) {
        this.linkCheckers = linkCheckers;
    }

    public boolean isSupported(String url) {
        return linkCheckers.stream().anyMatch(checker -> checker.supports(url));
    }

    public OffsetDateTime fetchLastUpdated(String url) {
        return linkCheckers.stream()
                .filter(checker -> checker.supports(url))
                .findFirst()
                .map(checker -> checker.fetchLastUpdated(url))
                .orElse(null);
    }

    public List<LinkChecker> getAll() {
        return linkCheckers;
    }
}

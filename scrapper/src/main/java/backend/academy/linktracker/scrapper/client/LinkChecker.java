package backend.academy.linktracker.scrapper.client;

import java.time.OffsetDateTime;

public interface LinkChecker {
    boolean supports(String url);

    OffsetDateTime fetchLastUpdated(String url);
}

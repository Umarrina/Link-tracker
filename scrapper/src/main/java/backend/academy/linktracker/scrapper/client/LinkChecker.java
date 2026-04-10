package backend.academy.linktracker.scrapper.client;

import java.sql.Timestamp;

public interface LinkChecker {
    boolean supports(String url);

    Timestamp fetchLastUpdated(String url);
}

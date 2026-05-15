package backend.academy.linktracker.scrapper.updater;

import backend.academy.linktracker.scrapper.model.UpdateEvent;
import java.sql.Timestamp;
import java.util.List;

public interface LinkUpdateFetcher {
    boolean supports(String url);

    List<UpdateEvent> fetchUpdates(String url, Timestamp since);
}

package backend.academy.linktracker.scrapper.dto.response;

import java.util.List;
import java.util.Set;

public record LinkResponse(Long id, String url, Set<String> tags, List<String> filters) {
    public LinkResponse(Long id, String url, Set<String> tags) {
        this(id, url, tags, List.of());
    }
}

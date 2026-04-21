package backend.academy.linktracker.scrapper.dto.response;

import java.util.List;

public record ListLinksResponse(List<LinkResponse> links, Integer size) {
    public ListLinksResponse(List<LinkResponse> links) {
        this(links, links.size());
    }
}

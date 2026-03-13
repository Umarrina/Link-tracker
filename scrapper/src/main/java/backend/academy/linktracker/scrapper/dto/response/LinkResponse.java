package backend.academy.linktracker.scrapper.dto.response;

import java.util.Set;

public record LinkResponse(
    Long id,
    String url,
    Set<String> tags
) {}

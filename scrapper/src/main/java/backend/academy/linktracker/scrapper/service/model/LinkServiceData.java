package backend.academy.linktracker.scrapper.service.model;

import java.time.OffsetDateTime;
import java.util.Set;

public record LinkServiceData(
    Long id,
    String url,
    OffsetDateTime lastUpdated,
    Set<String> tags,
    Long chatId
) {}

package backend.academy.linktracker.scrapper.service.model;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.util.Set;

public record LinkServiceData(Long id, String url, Timestamp lastUpdated, Set<String> tags, Long chatId) {}

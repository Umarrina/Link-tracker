package backend.academy.linktracker.bot.dto;

import java.util.Set;

public record LinkResponse(
    Long id,
    String url,
    Set<String> tags
) {}

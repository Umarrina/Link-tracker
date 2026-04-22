package backend.academy.linktracker.bot.dto;

import org.jetbrains.annotations.NotNull;
import java.util.List;

public record ListLinksResponse(@NotNull List<LinkResponse> links, Integer size) {}

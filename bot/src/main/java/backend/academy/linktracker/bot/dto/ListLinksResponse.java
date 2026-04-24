package backend.academy.linktracker.bot.dto;

import java.util.List;
import org.jetbrains.annotations.NotNull;

public record ListLinksResponse(@NotNull List<LinkResponse> links, Integer size) {}

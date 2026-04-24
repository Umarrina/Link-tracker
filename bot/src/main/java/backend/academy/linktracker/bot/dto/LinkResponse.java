package backend.academy.linktracker.bot.dto;

import java.util.List;
import java.util.Set;
import org.jetbrains.annotations.NotNull;

public record LinkResponse(@NotNull Long id, @NotNull String url, Set<String> tags, List<String> filters) {
    public LinkResponse(Long id, String url, Set<String> tags) {
        this(id, url, tags, List.of());
    }
}

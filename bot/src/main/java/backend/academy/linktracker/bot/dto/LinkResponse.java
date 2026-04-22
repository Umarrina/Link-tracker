package backend.academy.linktracker.bot.dto;

import org.jetbrains.annotations.NotNull;
import java.util.List;
import java.util.Set;

public record LinkResponse(@NotNull Long id, @NotNull String url, Set<String> tags, List<String> filters) {
    public LinkResponse(Long id, String url, Set<String> tags) {
        this(id, url, tags, List.of());
    }
}

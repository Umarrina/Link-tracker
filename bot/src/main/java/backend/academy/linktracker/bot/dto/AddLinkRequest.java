package backend.academy.linktracker.bot.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public record AddLinkRequest(@NotBlank String link, Set<String> tags, Set<String> filters) {}

package backend.academy.linktracker.scrapper.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.sql.Timestamp;
import java.time.OffsetDateTime;

public record GitHubRepositoryResponse(
        @JsonProperty("updated_at") Timestamp updatedAt) {}

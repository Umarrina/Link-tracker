package backend.academy.linktracker.scrapper.updater.mapper;

import backend.academy.linktracker.scrapper.model.UpdateEvent;
import com.fasterxml.jackson.databind.JsonNode;
import java.sql.Timestamp;
import java.time.Instant;

public final class StackOverflowEventMapper {

    private StackOverflowEventMapper() {}

    public static UpdateEvent mapAnswer(JsonNode item, String questionId, int previewMaxLength) {
        Timestamp createdAt = getTimestamp(item);
        String body = item.has("body") ? item.get("body").asText() : "";
        String preview = truncate(body, previewMaxLength);
        String author = item.get("owner").get("display_name").asText();
        return new UpdateEvent("Answer to question " + questionId, author, createdAt, preview, "answer");
    }

    public static UpdateEvent mapComment(JsonNode item, String questionId, int previewMaxLength) {
        Timestamp createdAt = getTimestamp(item);
        String body = item.has("body") ? item.get("body").asText() : "";
        String preview = truncate(body, previewMaxLength);
        String author = item.get("owner").get("display_name").asText();
        return new UpdateEvent("Comment on question " + questionId, author, createdAt, preview, "comment");
    }

    public static Timestamp getTimestamp(JsonNode item) {
        long seconds = item.get("creation_date").asLong();
        return Timestamp.from(Instant.ofEpochSecond(seconds));
    }

    private static String truncate(String text, int maxLength) {
        return text.length() > maxLength ? text.substring(0, maxLength) : text;
    }
}

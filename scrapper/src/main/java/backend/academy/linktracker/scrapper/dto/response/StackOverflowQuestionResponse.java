package backend.academy.linktracker.scrapper.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;

public class StackOverflowQuestionResponse {
    private List<Item> items;

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }

    public static class Item {
        @JsonProperty("last_activity_date")
        private long lastActivityDate; // Unix timestamp

        public long getLastActivityDate() {
            return lastActivityDate;
        }

        public void setLastActivityDate(long lastActivityDate) {
            this.lastActivityDate = lastActivityDate;
        }
    }

    public OffsetDateTime getLastActivity() {
        if (items == null || items.isEmpty()) return null;
        return OffsetDateTime.ofInstant(
            Instant.ofEpochSecond(items.get(0).lastActivityDate),
            java.time.ZoneOffset.UTC
        );
    }
}

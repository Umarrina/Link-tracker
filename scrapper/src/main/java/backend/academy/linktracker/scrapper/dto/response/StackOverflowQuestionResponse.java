package backend.academy.linktracker.scrapper.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.sql.Timestamp;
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

    public Timestamp getLastActivity() {
        if (items == null || items.isEmpty()) return null;
        return Timestamp.from(Instant.ofEpochSecond(items.get(0).lastActivityDate));    }
}

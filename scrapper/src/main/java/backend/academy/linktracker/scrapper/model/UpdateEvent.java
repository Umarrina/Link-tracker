package backend.academy.linktracker.scrapper.model;

import java.sql.Timestamp;

public class UpdateEvent {
    private final String title;
    private final String author;
    private final Timestamp createdAt;
    private final String preview;
    private final String type;

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public String getPreview() {
        return preview;
    }

    public String getType() {
        return type;
    }

    public UpdateEvent(String title, String author, Timestamp createdAt, String preview, String type) {
        this.title = title;
        this.author = author;
        this.createdAt = createdAt;
        this.preview = preview;
        this.type = type;
    }
}

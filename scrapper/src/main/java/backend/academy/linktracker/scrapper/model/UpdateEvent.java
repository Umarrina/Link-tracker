package backend.academy.linktracker.scrapper.model;

import java.sql.Timestamp;

public record UpdateEvent (
    String title,
    String author,
    Timestamp createdAt,
    String preview,
    String type
) {}

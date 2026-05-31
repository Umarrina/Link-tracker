package backend.academy.linktracker.ai.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class RawUpdate {
    private Long id;
    private String description;
    private String author;

    @JsonProperty("tgChatIds")
    private List<Long> tgChatIds;

    public RawUpdate() {}

    public RawUpdate(Long id, String description, String author, List<Long> tgChatIds) {
        this.id = id;
        this.description = description;
        this.author = author;
        this.tgChatIds = tgChatIds;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public List<Long> getTgChatIds() {
        return tgChatIds;
    }

    public void setTgChatIds(List<Long> tgChatIds) {
        this.tgChatIds = tgChatIds;
    }
}

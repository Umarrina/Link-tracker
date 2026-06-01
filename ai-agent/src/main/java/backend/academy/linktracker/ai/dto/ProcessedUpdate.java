package backend.academy.linktracker.ai.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class ProcessedUpdate {
    private Long id;
    private String description;

    @JsonProperty("tgChatIds")
    private List<Long> tgChatIds;

    private Priority priority;

    public ProcessedUpdate() {}

    public ProcessedUpdate(Long id, String description, List<Long> tgChatIds, Priority priority) {
        this.id = id;
        this.description = description;
        this.tgChatIds = tgChatIds;
        this.priority = priority;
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

    public List<Long> getTgChatIds() {
        return tgChatIds;
    }

    public void setTgChatIds(List<Long> tgChatIds) {
        this.tgChatIds = tgChatIds;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }
}

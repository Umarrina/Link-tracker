package backend.academy.linktracker.ai.service;

import backend.academy.linktracker.ai.config.AiAgentProperties;
import backend.academy.linktracker.ai.dto.Priority;
import backend.academy.linktracker.ai.dto.ProcessedUpdate;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.RemovalCause;
import com.github.benmanes.caffeine.cache.Scheduler;
import com.google.common.annotations.VisibleForTesting;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class GroupingService {
    private static final Logger log = LoggerFactory.getLogger(GroupingService.class);
    private final AiAgentProperties properties;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @VisibleForTesting
    Cache<Long, List<ProcessedUpdate>> pendingUpdates;

    public GroupingService(AiAgentProperties properties,
                           KafkaTemplate<String, String> kafkaTemplate,
                           ObjectMapper objectMapper) {
        this.properties = properties;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init() {
        pendingUpdates = Caffeine.newBuilder()
            .expireAfterWrite(properties.getGrouping().getWindowMs(), TimeUnit.MILLISECONDS)
            .scheduler(Scheduler.systemScheduler())
            .removalListener((Long chatId, List<ProcessedUpdate> updates, RemovalCause cause) -> {
                if (cause != RemovalCause.EXPIRED && cause != RemovalCause.SIZE) {
                    return;
                }
                if (updates != null && !updates.isEmpty()) {
                    sendGrouped(chatId, updates);
                }
            })
            .build();
    }

    public void addUpdate(ProcessedUpdate update) {
        for (Long chatId : update.getTgChatIds()) {
            pendingUpdates.asMap().compute(chatId, (key, existing) -> {
                if (existing == null) {
                    existing = new ArrayList<>();
                }
                existing.add(update);
                return existing;
            });
        }
    }

    public void flush() {
        Map<Long, List<ProcessedUpdate>> snapshot = new HashMap<>(pendingUpdates.asMap());
        pendingUpdates.asMap().clear();
        for (Map.Entry<Long, List<ProcessedUpdate>> entry : snapshot.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                sendGrouped(entry.getKey(), entry.getValue());
            }
        }
    }

    private void sendGrouped(Long chatId, List<ProcessedUpdate> updates) {
        if (updates.isEmpty()) return;
        try {
            String topic = properties.getKafka().getProcessedTopic();
            if (updates.size() == 1) {
                String json = objectMapper.writeValueAsString(updates.get(0));
                kafkaTemplate.send(topic, json);
                log.info("Sent single update for chat {}: {}", chatId, json);
            } else {
                ProcessedUpdate grouped = groupUpdates(updates);
                String json = objectMapper.writeValueAsString(grouped);
                kafkaTemplate.send(topic, json);
                log.info("Sent grouped update for chat {}: {}", chatId, json);
            }
        } catch (Exception e) {
            log.error("Failed to send grouped update for chat {}: {}", chatId, e.getMessage(), e);
        }
    }

    private ProcessedUpdate groupUpdates(List<ProcessedUpdate> updates) {
        ProcessedUpdate first = updates.get(0);
        Long id = first.getId();
        List<Long> tgChatIds = List.of(first.getTgChatIds().get(0));

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < updates.size(); i++) {
            sb.append(i + 1).append(". ").append(updates.get(i).getDescription()).append("\n");
        }
        String groupedDescription = sb.toString().trim();

        Priority maxPriority = updates.stream()
            .map(ProcessedUpdate::getPriority)
            .max(Comparator.comparingInt(Priority::getValue))
            .orElse(Priority.MEDIUM);

        ProcessedUpdate grouped = new ProcessedUpdate();
        grouped.setId(id);
        grouped.setDescription(groupedDescription);
        grouped.setTgChatIds(tgChatIds);
        grouped.setPriority(maxPriority);
        return grouped;
    }

    public void clear() {
        pendingUpdates.asMap().clear();
    }
}

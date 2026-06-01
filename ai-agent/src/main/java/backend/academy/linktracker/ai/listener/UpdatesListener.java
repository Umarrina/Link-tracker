package backend.academy.linktracker.ai.listener;

import backend.academy.linktracker.ai.dto.ProcessedUpdate;
import backend.academy.linktracker.ai.dto.RawUpdate;
import backend.academy.linktracker.ai.service.FilteringService;
import backend.academy.linktracker.ai.service.SummarizationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class UpdatesListener {
    private static final Logger log = LoggerFactory.getLogger(UpdatesListener.class);
    private final FilteringService filteringService;
    private final SummarizationService summarizationService;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final ConcurrentMap<Long, Boolean> processedIds = new ConcurrentHashMap<>();

    public UpdatesListener(FilteringService filteringService,
                           SummarizationService summarizationService,
                           KafkaTemplate<String, String> kafkaTemplate,
                           ObjectMapper objectMapper) {
        this.filteringService = filteringService;
        this.summarizationService = summarizationService;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "link.raw-updates", containerFactory = "kafkaListenerContainerFactory")
    public void listen(String message) {
        try {
            RawUpdate update = objectMapper.readValue(message, RawUpdate.class);
            Long id = update.getId();
            log.info("Received raw update: id={}", id);

            // Дедупликация – игнорируем уже обработанные id
            if (processedIds.putIfAbsent(id, Boolean.TRUE) != null) {
                log.info("Duplicate update id={}, ignoring", id);
                return;
            }

            if (!filteringService.shouldProcess(update)) {
                log.info("Update filtered out: id={}", id);
                return;
            }

            String summarizedDescription = summarizationService.summarize(update.getDescription());
            ProcessedUpdate processed = new ProcessedUpdate(id, summarizedDescription, update.getTgChatIds(), "MEDIUM");

            String outputJson = objectMapper.writeValueAsString(processed);
            kafkaTemplate.send("link.processed-updates", outputJson);
            log.info("Sent processed update: id={}", id);

        } catch (Exception e) {
            log.error("Failed to process message: {}", message, e);
        }
    }
}

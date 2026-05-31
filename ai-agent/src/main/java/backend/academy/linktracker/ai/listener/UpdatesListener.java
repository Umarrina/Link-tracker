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

@Component
public class UpdatesListener {
    private static final Logger log = LoggerFactory.getLogger(UpdatesListener.class);
    private final FilteringService filteringService;
    private final SummarizationService summarizationService;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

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
            log.info("Received raw update: id={}", update.getId());

            if (!filteringService.shouldProcess(update)) {
                log.info("Update filtered out: id={}", update.getId());
                return;
            }

            String summarizedDescription = summarizationService.summarize(update.getDescription());

            ProcessedUpdate processed = new ProcessedUpdate(
                update.getId(),
                summarizedDescription,
                update.getTgChatIds(),
                "MEDIUM"
            );

            String outputJson = objectMapper.writeValueAsString(processed);
            kafkaTemplate.send("link.processed-updates", outputJson);
            log.info("Sent processed update: id={}", processed.getId());

        } catch (Exception e) {
            log.error("Failed to process message: {}", message, e);
        }
    }
}

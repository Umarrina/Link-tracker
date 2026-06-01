package backend.academy.linktracker.ai.listener;

import backend.academy.linktracker.ai.config.AiAgentProperties;
import backend.academy.linktracker.ai.dto.Priority;
import backend.academy.linktracker.ai.dto.ProcessedUpdate;
import backend.academy.linktracker.ai.dto.RawUpdate;
import backend.academy.linktracker.ai.service.FilteringService;
import backend.academy.linktracker.ai.service.GroupingService;
import backend.academy.linktracker.ai.service.PrioritizationService;
import backend.academy.linktracker.ai.service.SummarizationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class UpdatesListener {
    private static final Logger log = LoggerFactory.getLogger(UpdatesListener.class);
    private final FilteringService filteringService;
    private final SummarizationService summarizationService;
    private final PrioritizationService prioritizationService;
    private final GroupingService groupingService;
    private final ObjectMapper objectMapper;
    private final AiAgentProperties properties;

    public UpdatesListener(FilteringService filteringService,
                           SummarizationService summarizationService,
                           PrioritizationService prioritizationService,
                           GroupingService groupingService,
                           ObjectMapper objectMapper,
                           AiAgentProperties properties) {
        this.filteringService = filteringService;
        this.summarizationService = summarizationService;
        this.prioritizationService = prioritizationService;
        this.groupingService = groupingService;
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    @KafkaListener(topics = "#{@aiAgentProperties.kafka.rawTopic}", containerFactory = "kafkaListenerContainerFactory")
    public void listen(String message) {
        try {
            RawUpdate update = objectMapper.readValue(message, RawUpdate.class);
            log.info("Received raw update: id={}", update.getId());

            if (!filteringService.shouldProcess(update)) {
                log.info("Update filtered out: id={}", update.getId());
                return;
            }

            String summarizedDescription = summarizationService.summarize(update.getDescription());
            Priority priority = prioritizationService.determinePriority(summarizedDescription);

            ProcessedUpdate processed = new ProcessedUpdate();
            processed.setId(update.getId());
            processed.setDescription(summarizedDescription);
            processed.setTgChatIds(update.getTgChatIds());
            processed.setPriority(priority);

            groupingService.addUpdate(processed);
            log.info("Added update to grouping buffer: id={}", processed.getId());

        } catch (Exception e) {
            log.error("Failed to process message: {}", message, e);
        }
    }
}

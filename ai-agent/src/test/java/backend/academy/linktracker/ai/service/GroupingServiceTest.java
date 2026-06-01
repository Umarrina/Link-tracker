package backend.academy.linktracker.ai.service;

import backend.academy.linktracker.ai.config.AiAgentProperties;
import backend.academy.linktracker.ai.dto.Priority;
import backend.academy.linktracker.ai.dto.ProcessedUpdate;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GroupingServiceTest {

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;
    @Mock
    private AiAgentProperties properties;
    @Mock
    private AiAgentProperties.Grouping grouping;
    @Mock
    private AiAgentProperties.Kafka kafkaProperties;
    @Captor
    private ArgumentCaptor<String> jsonCaptor;

    private GroupingService groupingService;

    @BeforeEach
    void setUp() {
        when(properties.getGrouping()).thenReturn(grouping);
        when(grouping.getWindowMs()).thenReturn(50L);
        when(properties.getKafka()).thenReturn(kafkaProperties);
        when(kafkaProperties.getProcessedTopic()).thenReturn("link.processed-updates");
        groupingService = new GroupingService(properties, kafkaTemplate, new ObjectMapper());
        groupingService.init();
    }

    @Test
    void shouldSendSingleUpdateWithoutGrouping() throws Exception {
        ProcessedUpdate update = new ProcessedUpdate();
        update.setId(1L);
        update.setTgChatIds(List.of(123L));
        update.setPriority(Priority.MEDIUM);
        update.setDescription("Single");

        groupingService.addUpdate(update);
        groupingService.flush();

        verify(kafkaTemplate, timeout(1000).times(1))
            .send(eq("link.processed-updates"), jsonCaptor.capture());

        String json = jsonCaptor.getValue();
        assertThat(json).contains("\"id\":1");
        assertThat(json).contains("\"description\":\"Single\"");
    }

    @Test
    void shouldGroupTwoUpdatesForSameChat() throws Exception {
        ProcessedUpdate u1 = new ProcessedUpdate();
        u1.setId(1L);
        u1.setTgChatIds(List.of(123L));
        u1.setPriority(Priority.MEDIUM);
        u1.setDescription("First update");

        ProcessedUpdate u2 = new ProcessedUpdate();
        u2.setId(2L);
        u2.setTgChatIds(List.of(123L));
        u2.setPriority(Priority.HIGH);
        u2.setDescription("Second update");

        groupingService.addUpdate(u1);
        groupingService.addUpdate(u2);
        groupingService.flush();

        verify(kafkaTemplate, timeout(1000).times(1))
            .send(eq("link.processed-updates"), jsonCaptor.capture());

        String json = jsonCaptor.getValue();
        assertThat(json).contains("1. First update", "2. Second update");
        assertThat(json).contains("\"priority\":\"HIGH\"");
    }
}

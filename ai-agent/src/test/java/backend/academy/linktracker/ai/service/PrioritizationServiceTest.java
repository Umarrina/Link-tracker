package backend.academy.linktracker.ai.service;

import backend.academy.linktracker.ai.config.AiAgentProperties;
import backend.academy.linktracker.ai.dto.Priority;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PrioritizationServiceTest {
    @Mock
    private AiAgentProperties properties;
    @Mock
    private AiAgentProperties.Prioritization prioritization;
    private PrioritizationService service;

    @BeforeEach
    void setUp() {
        when(properties.getPrioritization()).thenReturn(prioritization);
        service = new PrioritizationService(properties);
    }

    @Test
    void shouldReturnHighWhenContainsHighKeyword() {
        when(prioritization.getHighKeywords()).thenReturn(List.of("critical", "urgent"));
        assertThat(service.determinePriority("This is a critical bug fix")).isEqualTo(Priority.HIGH);
    }

    @Test
    void shouldReturnLowWhenContainsLowKeywordAndNoHigh() {
        when(prioritization.getLowKeywords()).thenReturn(List.of("typo", "minor"));
        assertThat(service.determinePriority("Fix typo in readme")).isEqualTo(Priority.LOW);
    }

    @Test
    void shouldReturnMediumWhenNoKeywordsMatch() {
        assertThat(service.determinePriority("Just regular update")).isEqualTo(Priority.MEDIUM);
    }
}

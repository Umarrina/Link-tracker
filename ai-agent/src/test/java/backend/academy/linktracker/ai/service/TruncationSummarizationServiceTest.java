package backend.academy.linktracker.ai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.ai.config.AiAgentProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TruncationSummarizationServiceTest {
    @Mock
    private AiAgentProperties properties;

    @Mock
    private AiAgentProperties.Summarization summarization;

    private TruncationSummarizationService service;

    @BeforeEach
    void setUp() {
        when(properties.getSummarization()).thenReturn(summarization);
        service = new TruncationSummarizationService(properties);
    }

    @Test
    void shouldTruncateLongText() {
        when(summarization.getThreshold()).thenReturn(10);
        String longText = "This is a very long text that exceeds threshold";
        String result = service.summarize(longText);
        assertThat(result).isEqualTo("This is a ...");
        assertThat(result).hasSize(13);
    }

    @Test
    void shouldKeepShortText() {
        when(summarization.getThreshold()).thenReturn(50);
        String shortText = "Short text";
        String result = service.summarize(shortText);
        assertThat(result).isEqualTo(shortText);
    }
}

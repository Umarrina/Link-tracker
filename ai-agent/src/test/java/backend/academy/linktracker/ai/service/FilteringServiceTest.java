package backend.academy.linktracker.ai.service;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.ai.config.AiAgentProperties;
import backend.academy.linktracker.ai.dto.RawUpdate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FilteringServiceTest {

    private AiAgentProperties properties;
    private FilteringService service;

    @BeforeEach
    void setUp() {
        properties = new AiAgentProperties();
        service = new FilteringService(properties);
    }

    @Test
    void shouldFilterStopWord() {
        properties.getFiltering().setStopWords(List.of("spam"));
        properties.getFiltering().setExcludedAuthors(List.of());
        properties.getFiltering().setMinLength(0);
        RawUpdate update = new RawUpdate(1L, "this is spam content", "user", List.of(111L));
        assertThat(service.shouldProcess(update)).isFalse();
    }

    @Test
    void shouldFilterExcludedAuthor() {
        properties.getFiltering().setStopWords(List.of());
        properties.getFiltering().setExcludedAuthors(List.of("bot-user"));
        properties.getFiltering().setMinLength(0);
        RawUpdate update = new RawUpdate(1L, "good content", "bot-user", List.of(111L));
        assertThat(service.shouldProcess(update)).isFalse();
    }

    @Test
    void shouldFilterShortText() {
        properties.getFiltering().setStopWords(List.of());
        properties.getFiltering().setExcludedAuthors(List.of());
        properties.getFiltering().setMinLength(20);
        RawUpdate update = new RawUpdate(1L, "short", "user", List.of(111L));
        assertThat(service.shouldProcess(update)).isFalse();
    }

    @Test
    void shouldPassValidUpdate() {
        properties.getFiltering().setStopWords(List.of());
        properties.getFiltering().setExcludedAuthors(List.of());
        properties.getFiltering().setMinLength(5);
        RawUpdate update = new RawUpdate(1L, "valid long enough text", "user", List.of(111L));
        assertThat(service.shouldProcess(update)).isTrue();
    }
}

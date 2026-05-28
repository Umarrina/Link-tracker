package backend.academy.linktracker.bot.listener;

import static org.mockito.Mockito.*;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.service.UpdateService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkUpdateConsumerTest {

    @Mock
    private UpdateService updateService;

    private LinkUpdateConsumer consumer;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        consumer = new LinkUpdateConsumer(updateService, objectMapper);
    }

    @Test
    void consumeShouldCallProcessUpdate() throws Exception {
        LinkUpdate update = new LinkUpdate(1L, "https://example.com", "desc", java.util.List.of(123L));
        String json = objectMapper.writeValueAsString(update);

        consumer.consume(json);

        verify(updateService).processUpdate(argThat(u ->
            u.id().equals(1L) && u.url().equals("https://example.com")
        ));
    }

    @Test
    void consumeShouldHandleInvalidJson() {
        String invalidJson = "not a json";

        consumer.consume(invalidJson);

        verifyNoInteractions(updateService);
    }
}

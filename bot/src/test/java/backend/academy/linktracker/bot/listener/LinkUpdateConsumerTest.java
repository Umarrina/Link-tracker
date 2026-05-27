package backend.academy.linktracker.bot.listener;

import static org.mockito.Mockito.*;

import backend.academy.linktracker.avro.LinkUpdateEvent;
import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.service.UpdateService;
import java.util.List;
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

    @BeforeEach
    void setUp() {
        consumer = new LinkUpdateConsumer(updateService);
    }

    @Test
    void consumeShouldCallProcessUpdate() {
        LinkUpdateEvent avroEvent = LinkUpdateEvent.newBuilder()
                .setId(1L)
                .setUrl("https://example.com")
                .setDescription("desc")
                .setTgChatIds(List.of(123L))
                .build();

        consumer.consume(avroEvent);

        verify(updateService).processUpdate(any(LinkUpdate.class));
    }
}

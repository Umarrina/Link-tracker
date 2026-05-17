package backend.academy.linktracker.bot.listener;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.dto.LinkUpdateService;
import backend.academy.linktracker.bot.service.UpdateService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkUpdateConsumerTest {
    @Mock
    private UpdateService updateService;

    @InjectMocks
    private LinkUpdateConsumer consumer;

    @Test
    void consumeShouldCallProcessUpdate() {
        LinkUpdate update = new LinkUpdate(1L, "https://example.com", "desc", List.of(123L));
        consumer.consume(update);
        verify(updateService).processUpdate(any(LinkUpdateService.class));
    }
}

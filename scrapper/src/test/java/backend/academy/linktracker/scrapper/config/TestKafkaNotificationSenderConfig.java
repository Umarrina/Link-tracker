package backend.academy.linktracker.scrapper.config;

import backend.academy.linktracker.scrapper.client.sender.KafkaNotificationSender;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import static org.mockito.Mockito.mock;

@TestConfiguration
public class TestKafkaNotificationSenderConfig {

    @Bean
    @Primary
    public KafkaNotificationSender mockKafkaNotificationSender() {
        return mock(KafkaNotificationSender.class);
    }
}

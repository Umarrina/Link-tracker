package backend.academy.linktracker.scrapper.scheduler;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.scrapper.IntegrationTestBase;
import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.UpdateEvent;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.service.LinkUpdateService;
import backend.academy.linktracker.scrapper.updater.LinkUpdateFetcher;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(
        properties = {
            "app.kafka.topic.notifications=link-updates",
            "app.kafka.topic.replication-factor=1",
            "spring.kafka.consumer.auto-offset-reset=earliest"
        })
public class KafkaEndToEndIntegrationTest extends IntegrationTestBase {

    @TestConfiguration
    static class TestFetcherConfig {
        @Bean
        @Primary
        public LinkUpdateFetcher testLinkUpdateFetcher() {
            return new LinkUpdateFetcher() {
                @Override
                public boolean supports(String url) {
                    return true;
                }

                @Override
                public List<UpdateEvent> fetchUpdates(String url, Timestamp since) {
                    // возвращаем одно фиктивное событие, чтобы запустить отправку уведомления
                    return List.of(new UpdateEvent(
                            "Test title", "test author", Timestamp.from(Instant.now()), "test preview", "test"));
                }
            };
        }
    }

    @Autowired
    private LinkService linkService;

    @Autowired
    private LinkUpdateService linkUpdateService;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private LinkRepository linkRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${app.kafka.topic.notifications}")
    private String topic;

    @Test
    void shouldSendKafkaNotificationWhenLinkUpdated() throws Exception {
        Long chatId = 123L;
        chatRepository.save(new Chat(chatId));

        String url = "https://github.com/any/repo";
        linkService.addLink(chatId, url, Set.of());

        Link link = linkRepository.findByUrl(url).orElseThrow();
        link.setLastUpdated(Timestamp.from(Instant.now().minusSeconds(3600)));
        linkRepository.save(link);

        Properties consumerProps = new Properties();
        consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers());
        consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, "test-group-" + UUID.randomUUID());
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(consumerProps)) {
            consumer.subscribe(List.of(topic));

            linkUpdateService.processLink(link);

            var records = consumer.poll(Duration.ofSeconds(10));
            assertThat(records).isNotEmpty();

            var record = records.iterator().next();
            LinkUpdateRequest update = objectMapper.readValue(record.value(), LinkUpdateRequest.class);

            assertThat(update.url()).isEqualTo(url);
            assertThat(update.tgChatIds()).contains(chatId);
            assertThat(update.description()).isNotBlank();
        }
    }
}

package backend.academy.linktracker.scrapper.integration;

import backend.academy.linktracker.scrapper.IntegrationTestBase;
import backend.academy.linktracker.scrapper.dto.request.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class KafkaEndToEndTest extends IntegrationTestBase {

    @LocalServerPort
    private int port;

    @Value("${app.kafka.topic.notifications:link-updates}")
    private String topic;

    private final RestTemplate restTemplate = new RestTemplate();

    @DynamicPropertySource
    static void kafkaProps(DynamicPropertyRegistry registry) {
        registry.add("app.notification.mode", () -> "kafka");
    }

    @Test
    void shouldSendUpdateToKafkaWhenLinkAdded() {
        Long chatId = 4242L;
        String url = "https://github.com/test/repo";

        restTemplate.postForEntity("http://localhost:" + port + "/tg-chat/{id}", null, Void.class, chatId);

        AddLinkRequest request = new AddLinkRequest(url, Set.of("test"), Set.of());
        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", String.valueOf(chatId));
        HttpEntity<AddLinkRequest> entity = new HttpEntity<>(request, headers);
        restTemplate.exchange("http://localhost:" + port + "/links", HttpMethod.POST, entity, Void.class);

        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "test-group-" + UUID.randomUUID());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);
        props.put(JsonDeserializer.TRUSTED_PACKAGES, "*");
        props.put(JsonDeserializer.VALUE_DEFAULT_TYPE, LinkUpdateRequest.class);

        try (KafkaConsumer<String, LinkUpdateRequest> consumer = new KafkaConsumer<>(props)) {
            consumer.subscribe(List.of(topic));
            ConsumerRecords<String, LinkUpdateRequest> records = consumer.poll(Duration.ofSeconds(10));
            assertThat(records).isNotEmpty();
            LinkUpdateRequest update = records.iterator().next().value();
            assertThat(update.url()).isEqualTo(url);
            assertThat(update.tgChatIds()).contains(chatId);
        }
    }
}

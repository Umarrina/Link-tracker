package backend.academy.linktracker.ai;

import backend.academy.linktracker.ai.dto.Priority;
import backend.academy.linktracker.ai.dto.ProcessedUpdate;
import backend.academy.linktracker.ai.dto.RawUpdate;
import backend.academy.linktracker.ai.service.GroupingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.OffsetSpec;
import org.apache.kafka.clients.admin.RecordsToDelete;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.errors.UnknownTopicOrPartitionException;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
    "ai-agent.grouping.window-ms=100",
    "spring.kafka.admin.auto-create-topics=true",
    "ai-agent.filtering.min-length=0",
    "ai-agent.filtering.stop-words=spam,ads,promo",
    "ai-agent.filtering.excluded-authors=bot-user"
})
class KafkaIntegrationTest {

    private static final KafkaContainer KAFKA =
        new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.4.0"));

    static {
        KAFKA.start();
    }

    private static final String RAW_TOPIC = "test-raw-updates";
    private static final String PROCESSED_TOPIC = "test-processed-updates";

    @DynamicPropertySource
    static void kafkaProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
        registry.add("ai-agent.kafka.raw-topic", () -> RAW_TOPIC);
        registry.add("ai-agent.kafka.processed-topic", () -> PROCESSED_TOPIC);
    }

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private GroupingService groupingService;

    @BeforeEach
    void setUp() throws Exception {
        groupingService.clear();
        purgeTopic(RAW_TOPIC);
        purgeTopic(PROCESSED_TOPIC);
    }

    @AfterEach
    void tearDown() {
        groupingService.clear();
    }

    private void purgeTopic(String topic) {
        try (AdminClient admin = AdminClient.create(Map.of(
            AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers()))) {
            if (!admin.listTopics().names().get().contains(topic)) {
                return;
            }
            var partitions = admin.describeTopics(List.of(topic)).allTopicNames().get().get(topic).partitions().stream()
                .map(p -> new TopicPartition(topic, p.partition()))
                .collect(Collectors.toList());
            if (partitions.isEmpty()) return;
            Map<TopicPartition, Long> endOffsets = admin.listOffsets(
                    partitions.stream().collect(Collectors.toMap(tp -> tp, tp -> OffsetSpec.latest()))
                ).all().get().entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().offset()));
            Map<TopicPartition, RecordsToDelete> recordsToDelete = new HashMap<>();
            for (TopicPartition tp : partitions) {
                recordsToDelete.put(tp, RecordsToDelete.beforeOffset(endOffsets.get(tp)));
            }
            admin.deleteRecords(recordsToDelete).all().get();
        } catch (UnknownTopicOrPartitionException ignored) {
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private ProcessedUpdate sendAndReceive(RawUpdate raw) throws Exception {
        kafkaTemplate.send(RAW_TOPIC, objectMapper.writeValueAsString(raw)).get();

        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers());
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "test-" + UUID.randomUUID());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "true");

        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props)) {
            consumer.subscribe(List.of(PROCESSED_TOPIC));
            AtomicReference<ProcessedUpdate> result = new AtomicReference<>();
            Awaitility.await()
                .atMost(Duration.ofSeconds(10))
                .pollInterval(Duration.ofMillis(100))
                .until(() -> {
                    ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(100));
                    if (records.isEmpty()) return false;
                    result.set(objectMapper.readValue(records.iterator().next().value(), ProcessedUpdate.class));
                    return true;
                });
            return result.get();
        }
    }

    private ProcessedUpdate consumeProcessed() throws Exception {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers());
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "test-" + UUID.randomUUID());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "true");

        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props)) {
            consumer.subscribe(List.of(PROCESSED_TOPIC));
            AtomicReference<ProcessedUpdate> result = new AtomicReference<>();
            Awaitility.await()
                .atMost(Duration.ofSeconds(10))
                .pollInterval(Duration.ofMillis(100))
                .until(() -> {
                    ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(100));
                    if (records.isEmpty()) return false;
                    result.set(objectMapper.readValue(records.iterator().next().value(), ProcessedUpdate.class));
                    return true;
                });
            return result.get();
        }
    }

    @Test
    void shouldSetPriorityHighForHighKeyword() throws Exception {
        RawUpdate raw = new RawUpdate(100L, "This is a critical security fix", "user", List.of(111L));
        ProcessedUpdate processed = sendAndReceive(raw);
        assertThat(processed.getPriority()).isEqualTo(Priority.HIGH);
    }

    @Test
    void shouldSetPriorityMediumWhenNoKeywords() throws Exception {
        RawUpdate raw = new RawUpdate(102L, "Regular update with neutral text", "user", List.of(111L));
        ProcessedUpdate processed = sendAndReceive(raw);
        assertThat(processed.getPriority()).isEqualTo(Priority.MEDIUM);
    }

    @Test
    void shouldSetPriorityLowForLowKeyword() throws Exception {
        RawUpdate raw = new RawUpdate(101L, "Fix typo in readme", "user", List.of(111L));
        ProcessedUpdate processed = sendAndReceive(raw);
        assertThat(processed.getPriority()).isEqualTo(Priority.LOW);
    }

    @Test
    void shouldGroupMultipleUpdatesForSameChat() throws Exception {
        Long chatId = 999L;
        RawUpdate update1 = new RawUpdate(200L, "First message", "user", List.of(chatId));
        RawUpdate update2 = new RawUpdate(201L, "Second message", "user", List.of(chatId));

        kafkaTemplate.send(RAW_TOPIC, objectMapper.writeValueAsString(update1)).get();
        kafkaTemplate.send(RAW_TOPIC, objectMapper.writeValueAsString(update2)).get();

        ProcessedUpdate grouped = consumeProcessed();
        assertThat(grouped.getDescription()).contains("1. First message", "2. Second message");
        assertThat(grouped.getPriority()).isEqualTo(Priority.MEDIUM);
    }

    @Test
    void shouldNotGroupSingleUpdate() throws Exception {
        RawUpdate single = new RawUpdate(300L, "Single message", "user", List.of(888L));
        ProcessedUpdate processed = sendAndReceive(single);
        assertThat(processed.getDescription()).isEqualTo("Single message");
    }

    @Test
    void shouldPublishProcessedUpdate() throws Exception {
        RawUpdate raw = new RawUpdate(400L, "Valid update", "good-author", List.of(555L));
        ProcessedUpdate processed = sendAndReceive(raw);
        assertThat(processed.getId()).isEqualTo(400L);
    }

    @Test
    void shouldNotPublishFilteredUpdate() throws Exception {
        RawUpdate filtered = new RawUpdate(500L, "This is spam message", "user", List.of(666L));
        kafkaTemplate.send(RAW_TOPIC, objectMapper.writeValueAsString(filtered)).get();

        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers());
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "test-" + UUID.randomUUID());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "true");

        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props)) {
            consumer.subscribe(List.of(PROCESSED_TOPIC));
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(2));
            assertThat(records).isEmpty();
        }
    }
}

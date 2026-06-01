package backend.academy.linktracker.ai.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic rawUpdatesTopic() {
        return TopicBuilder.name("link.raw-updates")
            .partitions(1)
            .replicas(1)
            .build();
    }

    @Bean
    public NewTopic processedUpdatesTopic() {
        return TopicBuilder.name("link.processed-updates")
            .partitions(1)
            .replicas(1)
            .build();
    }
}

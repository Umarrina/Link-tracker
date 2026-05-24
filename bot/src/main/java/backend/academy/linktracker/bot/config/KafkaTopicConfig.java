package backend.academy.linktracker.bot.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("!test")
public class KafkaTopicConfig {

    @Value("${app.kafka.topic.notifications}")
    private String topic;

    @Value("${app.kafka.topic.partitions:3}")
    private int partitions;

    @Value("${app.kafka.topic.replication-factor:1}")
    private short replicationFactor;

    @Bean
    public NewTopic notificationsTopic() {
        return new NewTopic(topic, partitions, replicationFactor);
    }
}

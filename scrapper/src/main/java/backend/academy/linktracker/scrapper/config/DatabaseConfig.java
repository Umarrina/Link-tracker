package backend.academy.linktracker.scrapper.config;

import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.LinkTagRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repository.adapters.ChatRepositoryJpaAdapter;
import backend.academy.linktracker.scrapper.repository.adapters.LinkRepositoryJpaAdapter;
import backend.academy.linktracker.scrapper.repository.adapters.SubscriptionRepositoryJpaAdapter;
import backend.academy.linktracker.scrapper.repository.jpa.ChatRepositoryJpa;
import backend.academy.linktracker.scrapper.repository.jpa.LinkRepositoryJpa;
import backend.academy.linktracker.scrapper.repository.jpa.LinkTagRepositoryJpa;
import backend.academy.linktracker.scrapper.repository.jpa.SubscriptionRepositoryJpa;
import backend.academy.linktracker.scrapper.repository.sql.ChatRepositorySql;
import backend.academy.linktracker.scrapper.repository.sql.LinkRepositorySql;
import backend.academy.linktracker.scrapper.repository.sql.LinkTagRepositorySql;
import backend.academy.linktracker.scrapper.repository.sql.SubscriptionRepositorySql;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class DatabaseConfig {

    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "ORM", matchIfMissing = true)
    public ChatRepository chatRepositoryORM(ChatRepositoryJpa chatRepository) {
        return new ChatRepositoryJpaAdapter(chatRepository);
    }

    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "ORM", matchIfMissing = true)
    public LinkRepository linkRepositoryORM(LinkRepositoryJpa linkRepository) {
        return new LinkRepositoryJpaAdapter(linkRepository);
    }

    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "ORM", matchIfMissing = true)
    public SubscriptionRepository subscriptionRepositoryORM(
            SubscriptionRepositoryJpa subscriptionRepository,
            ChatRepositoryJpa chatRepository,
            LinkRepositoryJpa linkRepository,
            LinkTagRepositoryJpa linkTagRepository) {
        return new SubscriptionRepositoryJpaAdapter(
                subscriptionRepository, chatRepository, linkRepository, linkTagRepository);
    }

    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
    public ChatRepository chatRepositorySQL(JdbcTemplate jdbcTemplate) {
        return new ChatRepositorySql(jdbcTemplate);
    }

    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
    public LinkRepository linkRepositorySQL(JdbcTemplate jdbcTemplate) {
        return new LinkRepositorySql(jdbcTemplate);
    }

    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
    public SubscriptionRepository subscriptionRepositorySQL(JdbcTemplate jdbcTemplate) {
        return new SubscriptionRepositorySql(jdbcTemplate);
    }

    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
    public LinkTagRepository linkTagRepositorySQL(JdbcTemplate jdbcTemplate) {
        return new LinkTagRepositorySql(jdbcTemplate);
    }
}

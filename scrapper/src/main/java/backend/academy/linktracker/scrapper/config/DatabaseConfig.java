package backend.academy.linktracker.scrapper.config;

import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.LinkTagRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import backend.academy.linktracker.scrapper.repository.adapters.ChatRepositoryJPAAdapter;
import backend.academy.linktracker.scrapper.repository.adapters.LinkRepositoryJPAAdapter;
import backend.academy.linktracker.scrapper.repository.adapters.SubscriptionRepositoryJPAAdapter;
import backend.academy.linktracker.scrapper.repository.jpa.ChatRepositoryJPA;
import backend.academy.linktracker.scrapper.repository.jpa.LinkRepositoryJPA;
import backend.academy.linktracker.scrapper.repository.jpa.LinkTagRepositoryJPA;
import backend.academy.linktracker.scrapper.repository.jpa.SubscriptionRepositoryJPA;
import backend.academy.linktracker.scrapper.repository.sql.ChatRepositorySQL;
import backend.academy.linktracker.scrapper.repository.sql.LinkRepositorySQL;
import backend.academy.linktracker.scrapper.repository.sql.SubscriptionRepositorySQL;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class DatabaseConfig {

    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "ORM", matchIfMissing = true)
    public ChatRepository chatRepositoryORM(ChatRepositoryJPA chatRepository) {
        return new ChatRepositoryJPAAdapter(chatRepository);
    }

    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "ORM", matchIfMissing = true)
    public LinkRepository linkRepositoryORM(LinkRepositoryJPA linkRepository) {
        return new LinkRepositoryJPAAdapter(linkRepository);
    }

    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "ORM", matchIfMissing = true)
    public SubscriptionRepository subscriptionRepositoryORM(SubscriptionRepositoryJPA subscriptionRepository, ChatRepositoryJPA chatRepository, LinkRepositoryJPA linkRepository, LinkTagRepositoryJPA linkTagRepository) {
        return new SubscriptionRepositoryJPAAdapter(subscriptionRepository, chatRepository, linkRepository, linkTagRepository);
    }

    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
    public ChatRepository chatRepositorySQL(JdbcTemplate jdbcTemplate) {
        return new ChatRepositorySQL(jdbcTemplate);
    }

    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
    public LinkRepository linkRepositorySQL(JdbcTemplate jdbcTemplate) {
        return new LinkRepositorySQL(jdbcTemplate);
    }

    @Bean
    @ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
    public SubscriptionRepository subscriptionRepositorySQL(JdbcTemplate jdbcTemplate) {
        return new SubscriptionRepositorySQL(jdbcTemplate);
    }
}

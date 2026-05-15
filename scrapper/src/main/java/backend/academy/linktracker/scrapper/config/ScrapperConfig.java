package backend.academy.linktracker.scrapper.config;

import backend.academy.linktracker.scrapper.properties.GithubProperties;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import backend.academy.linktracker.scrapper.scheduler.SchedulerProperties;
import backend.academy.linktracker.scrapper.updater.GitHubUpdateFetcher;
import backend.academy.linktracker.scrapper.updater.LinkUpdateFetcher;
import backend.academy.linktracker.scrapper.updater.StackOverflowUpdateFetcher;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({SchedulerProperties.class, GithubProperties.class, StackoverflowProperties.class})
public class ScrapperConfig {

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    @Bean
    public List<LinkUpdateFetcher> linkUpdateFetchers(
            GithubProperties githubProps,
            StackoverflowProperties stackProps,
            ObjectMapper objectMapper,
            SchedulerProperties schedulerProperties) {
        return List.of(
                new GitHubUpdateFetcher(githubProps, objectMapper, schedulerProperties),
                new StackOverflowUpdateFetcher(stackProps, objectMapper, schedulerProperties));
    }
}

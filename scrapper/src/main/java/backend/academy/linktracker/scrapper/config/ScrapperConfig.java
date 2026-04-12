package backend.academy.linktracker.scrapper.config;

import backend.academy.linktracker.scrapper.SchedulerProperties;
import backend.academy.linktracker.scrapper.client.GitHubUpdateFetcher;
import backend.academy.linktracker.scrapper.client.LinkUpdateFetcher;
import backend.academy.linktracker.scrapper.client.StackOverflowUpdateFetcher;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@EnableConfigurationProperties({SchedulerProperties.class, GithubProperties.class, StackoverflowProperties.class})
public class ScrapperConfig {

    @Bean
    public List<LinkUpdateFetcher> linkUpdateFetchers(GithubProperties githubProps,
                                                      StackoverflowProperties stackProps) {
        return List.of(
            new GitHubUpdateFetcher(githubProps),
            new StackOverflowUpdateFetcher(stackProps)
        );
    }
}

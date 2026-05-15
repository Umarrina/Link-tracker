package backend.academy.linktracker.scrapper.config;

import backend.academy.linktracker.scrapper.scheduler.SchedulerProperties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class SchedulerConfig {

    @Bean(destroyMethod = "shutdown")
    public ExecutorService linkUpdateExecutor(SchedulerProperties schedulerProperties) {
        return Executors.newFixedThreadPool(schedulerProperties.getThreads());
    }
}

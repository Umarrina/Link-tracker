package backend.academy.linktracker.scrapper.scheduler;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.scheduler")
@Validated
@Getter
@Setter
public class SchedulerProperties {
    private long interval = 60000;
    private int batchSize = 100;
    private int threads = 1;
    private int previewMaxLength = 200;
}

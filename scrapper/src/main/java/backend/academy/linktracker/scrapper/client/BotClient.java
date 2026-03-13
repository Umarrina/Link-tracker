package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class BotClient {
    private static final Logger log = LoggerFactory.getLogger(BotClient.class);
    private final RestClient restClient;

    public BotClient(@Value("${app.bot.base-url}") String botBaseUrl) {
        this.restClient = RestClient.builder()
            .baseUrl(botBaseUrl)
            .build();
    }

    public void sendUpdate(LinkUpdateRequest update) {
        MDC.put("updateId", String.valueOf(update.id()));
        MDC.put("url", update.url());
        try {
            restClient.post()
                .uri("/updates")
                .body(update)
                .retrieve()
                .toBodilessEntity();
            log.info("Update sent successfully");
        } catch (Exception e) {
            log.error("Failed to send update to bot", e);
            throw e;
        } finally {
            MDC.clear();
        }
    }
}

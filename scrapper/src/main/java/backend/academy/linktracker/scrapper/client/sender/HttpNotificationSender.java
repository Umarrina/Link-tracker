package backend.academy.linktracker.scrapper.client.sender;

import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;
import backend.academy.linktracker.scrapper.exception.BotClientException;
import backend.academy.linktracker.scrapper.exception.BotServerException;
import backend.academy.linktracker.scrapper.properties.BotProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;

@Component
@ConditionalOnProperty(name = "app.notification.mode", havingValue = "http", matchIfMissing = true)
public class HttpNotificationSender implements NotificationSender {
    private static final Logger log = LoggerFactory.getLogger(HttpNotificationSender.class);
    private final RestClient restClient;

    public HttpNotificationSender(BotProperties botProperties) {
        this.restClient =
                RestClient.builder().baseUrl(botProperties.getBaseUrl()).build();
    }

    @Override
    public void send(LinkUpdateRequest update) {
        MDC.put("updateId", String.valueOf(update.id()));
        MDC.put("url", update.url());
        try {
            restClient.post().uri("/updates").body(update).retrieve().toBodilessEntity();
            log.info("Update sent successfully");
        } catch (HttpStatusCodeException e) {
            if (e.getStatusCode().is5xxServerError()) {
                throw new BotServerException("Bot server error: " + e.getStatusCode(), e);
            } else {
                throw new BotClientException("Bot client error: " + e.getStatusCode(), e);
            }
        } catch (Exception e) {
            log.error("Failed to send update to bot", e);
            throw new BotClientException("Failed to send update", e);
        } finally {
            MDC.clear();
        }
    }
}

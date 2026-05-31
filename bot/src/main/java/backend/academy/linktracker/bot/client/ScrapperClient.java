package backend.academy.linktracker.bot.client;

import backend.academy.linktracker.bot.dto.AddLinkRequest;
import backend.academy.linktracker.bot.dto.ListLinksResponse;
import backend.academy.linktracker.bot.dto.RemoveLinkRequest;
import backend.academy.linktracker.bot.exception.LinkAlreadyTrackedException;
import backend.academy.linktracker.bot.exception.ScrapperClientException;
import backend.academy.linktracker.bot.exception.ScrapperServerException;
import java.io.IOException;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@Component
@Slf4j
public class ScrapperClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public ScrapperClient(@Value("${app.scrapper.base-url}") String baseUrl) {
        this.baseUrl = baseUrl;
        this.restTemplate = new RestTemplate();
    }

    @Retryable(
            retryFor = {HttpServerErrorException.class, IOException.class},
            maxAttemptsExpression = "${app.resilience.retry.max-attempts:3}",
            backoff = @Backoff(delayExpression = "${app.resilience.retry.backoff-ms:1000}"))
    public void registerChat(Long chatId) {
        String url = baseUrl + "/tg-chat/" + chatId;
        try {
            restTemplate.postForEntity(url, null, Void.class);
        } catch (HttpStatusCodeException e) {
            handleError(e);
        }
    }

    @Retryable(retryFor = {HttpServerErrorException.class, IOException.class})
    public void deleteChat(Long chatId) {
        String url = baseUrl + "/tg-chat/" + chatId;
        try {
            restTemplate.delete(url);
        } catch (HttpStatusCodeException e) {
            handleError(e);
        }
    }

    @Retryable(retryFor = {HttpServerErrorException.class, IOException.class})
    public ListLinksResponse getLinks(Long chatId) {
        String url = baseUrl + "/links";
        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", String.valueOf(chatId));
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        try {
            ResponseEntity<ListLinksResponse> response =
                    restTemplate.exchange(url, HttpMethod.GET, entity, ListLinksResponse.class);
            return response.getBody();
        } catch (HttpStatusCodeException e) {
            handleError(e);
            return null;
        }
    }

    @Retryable(retryFor = {HttpServerErrorException.class, IOException.class})
    public void addLink(Long chatId, String url, Set<String> tags) {
        String endpoint = baseUrl + "/links";
        AddLinkRequest requestBody = new AddLinkRequest(url, tags, Set.of());
        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", String.valueOf(chatId));
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<AddLinkRequest> entity = new HttpEntity<>(requestBody, headers);
        try {
            restTemplate.exchange(endpoint, HttpMethod.POST, entity, Void.class);
        } catch (HttpStatusCodeException e) {
            if (e.getStatusCode() == HttpStatus.CONFLICT) {
                throw new LinkAlreadyTrackedException("already_tracked");
            }
            handleError(e);
        }
    }

    @Retryable(retryFor = {HttpServerErrorException.class, IOException.class})
    public void removeLink(Long chatId, String url) {
        String endpoint = baseUrl + "/links";
        RemoveLinkRequest requestBody = new RemoveLinkRequest(url);
        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", String.valueOf(chatId));
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<RemoveLinkRequest> entity = new HttpEntity<>(requestBody, headers);
        try {
            restTemplate.exchange(endpoint, HttpMethod.DELETE, entity, Void.class);
        } catch (HttpStatusCodeException e) {
            handleError(e);
        }
    }

    private void handleError(HttpStatusCodeException e) {
        log.error("Scrapper error: {} {}", e.getStatusCode().value(), e.getStatusText());
        if (e.getStatusCode().is5xxServerError()) {
            throw new ScrapperServerException(
                    "Scrapper service error: " + e.getStatusCode().value(), e);
        } else {
            throw new ScrapperClientException(
                    "Scrapper client error: " + e.getStatusCode().value(), e);
        }
    }
}

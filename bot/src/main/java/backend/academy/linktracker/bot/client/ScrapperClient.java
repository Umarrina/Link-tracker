package backend.academy.linktracker.bot.client;

import backend.academy.linktracker.bot.dto.AddLinkRequest;
import backend.academy.linktracker.bot.dto.ListLinksResponse;
import backend.academy.linktracker.bot.dto.RemoveLinkRequest;
import backend.academy.linktracker.bot.exception.LinkAlreadyTrackedException;
import backend.academy.linktracker.bot.exception.ScrapperClientException;
import backend.academy.linktracker.bot.exception.ScrapperServerException;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class ScrapperClient {
    private final RestClient restClient;

    public ScrapperClient(@Value("${app.scrapper.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultStatusHandler(HttpStatusCode::isError, (req, res) -> {
                    log.error("Scrapper error: {} {}", res.getStatusCode(), res.getStatusText());
                    if (res.getStatusCode().is5xxServerError()) {
                        throw new ScrapperServerException("Scrapper service error: " + res.getStatusCode());
                    } else {
                        throw new ScrapperClientException("Scrapper client error: " + res.getStatusCode());
                    }
                })
                .build();
    }

    public void registerChat(Long chatId) {
        restClient.post().uri("/tg-chat/{id}", chatId).retrieve().toBodilessEntity();
    }

    public void deleteChat(Long chatId) {
        restClient.delete().uri("/tg-chat/{id}", chatId).retrieve().toBodilessEntity();
    }

    public ListLinksResponse getLinks(Long chatId, String tag) {
        return restClient
                .get()
                .uri(uriBuilder -> {
                    var uri = uriBuilder.path("/links");
                    if (tag != null && !tag.isBlank()) {
                        uri.queryParam("tag", tag);
                    }
                    return uri.build();
                })
                .header("Tg-Chat-Id", String.valueOf(chatId))
                // не знаю причину, но лично у меня idea отмечает это место ошибкой и требует поменять метод на
                // .notify()
                // при этом запускается все без проблем, и бот работает
                .retrieve()
                .body(ListLinksResponse.class);
    }

    public void addLink(Long chatId, String url, Set<String> tags) {
        AddLinkRequest request = new AddLinkRequest(url, tags);
        restClient
                .post()
                .uri("/links")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .body(request)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                    if (res.getStatusCode() == HttpStatus.CONFLICT) {
                        throw new LinkAlreadyTrackedException("already_tracked");
                    }
                    throw new ScrapperClientException("Scrapper client error: " + res.getStatusCode());
                })
                .toBodilessEntity();
    }

    public void removeLink(Long chatId, String url) {
        RemoveLinkRequest request = new RemoveLinkRequest(url);
        restClient
                .method(HttpMethod.DELETE)
                .uri("/links")
                .header("Tg-Chat-Id", String.valueOf(chatId))
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }
}

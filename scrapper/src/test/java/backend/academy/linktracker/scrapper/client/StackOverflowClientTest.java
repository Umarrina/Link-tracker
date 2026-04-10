package backend.academy.linktracker.scrapper.client;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import java.lang.reflect.Field;
import java.sql.Timestamp;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

class StackOverflowClientTest {

    @RegisterExtension
    static WireMockExtension wireMock = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    private StackOverflowClient stackOverflowClient;

    @BeforeEach
    void setUp() throws Exception {
        StackoverflowProperties props = new StackoverflowProperties();
        props.setKey("fake-key");
        props.setAccessToken("fake-token");
        stackOverflowClient = new StackOverflowClient(props);
        RestClient restClient = RestClient.builder().baseUrl(wireMock.baseUrl()).build();
        Field field = StackOverflowClient.class.getDeclaredField("restClient");
        field.setAccessible(true);
        field.set(stackOverflowClient, restClient);
    }

    @Test
    void fetchLastUpdated_shouldReturnDateWhen200() {
        Timestamp expected = Timestamp.from(Instant.parse("2025-03-14T12:00:00Z"));

        wireMock.stubFor(get(urlPathEqualTo("/questions/12345"))
                .withQueryParam("site", equalTo("stackoverflow"))
                .withQueryParam("key", equalTo("fake-key"))
                .withQueryParam("access_token", equalTo("fake-token"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(String.format("""
                                {
                                  "items": [
                                    {
                                      "last_activity_date": %d
                                    }
                                  ]
                                }
                                """, expected.getTime() / 1000))));

        Timestamp result = stackOverflowClient.fetchLastUpdated("https://stackoverflow.com/questions/12345");

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void fetchLastUpdated_shouldThrowExceptionWhen404() {
        wireMock.stubFor(get(urlPathEqualTo("/questions/12345"))
                .withQueryParam("site", equalTo("stackoverflow"))
                .willReturn(aResponse().withStatus(404)));

        assertThatThrownBy(() -> stackOverflowClient.fetchLastUpdated("https://stackoverflow.com/questions/12345"))
                .isInstanceOf(HttpClientErrorException.NotFound.class);
    }

    @Test
    void fetchLastUpdated_shouldReturnNullWhenEmptyItems() {
        wireMock.stubFor(get(urlPathEqualTo("/questions/12345"))
                .withQueryParam("site", equalTo("stackoverflow"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"items\": []}")));

        Timestamp result = stackOverflowClient.fetchLastUpdated("https://stackoverflow.com/questions/12345");

        assertThat(result).isNull();
    }

    @Test
    void supports_shouldReturnTrueForValidStackOverflowUrl() {
        assertThat(stackOverflowClient.supports("https://stackoverflow.com/questions/12345"))
                .isTrue();
        assertThat(stackOverflowClient.supports("https://stackoverflow.com/questions/12345/"))
                .isTrue();
        assertThat(stackOverflowClient.supports("https://github.com/owner/repo"))
                .isFalse();
    }
}

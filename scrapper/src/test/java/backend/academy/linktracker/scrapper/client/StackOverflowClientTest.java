package backend.academy.linktracker.scrapper.client;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import backend.academy.linktracker.scrapper.properties.StackoverflowProperties;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import java.lang.reflect.Field;
import java.time.OffsetDateTime;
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
        // ARRANGE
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
        // ARRANGE
        wireMock.stubFor(get(urlPathEqualTo("/questions/12345"))
                .withQueryParam("site", equalTo("stackoverflow"))
                .withQueryParam("key", equalTo("fake-key"))
                .withQueryParam("access_token", equalTo("fake-token"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "items": [
                                    {
                                      "last_activity_date": 1741953600
                                    }
                                  ]
                                }
                                """)));

        // ACT
        OffsetDateTime result = stackOverflowClient.fetchLastUpdated("https://stackoverflow.com/questions/12345");

        // ASSERT
        assertThat(result).isEqualTo(OffsetDateTime.parse("2025-03-14T12:00:00Z"));
    }

    @Test
    void fetchLastUpdated_shouldThrowExceptionWhen404() {
        // ARRANGE
        wireMock.stubFor(get(urlPathEqualTo("/questions/12345"))
                .withQueryParam("site", equalTo("stackoverflow"))
                .willReturn(aResponse().withStatus(404)));

        // ACT & ASSERT
        assertThatThrownBy(() -> stackOverflowClient.fetchLastUpdated("https://stackoverflow.com/questions/12345"))
                .isInstanceOf(HttpClientErrorException.NotFound.class);
    }

    @Test
    void fetchLastUpdated_shouldReturnNullWhenEmptyItems() {
        // ARRANGE
        wireMock.stubFor(get(urlPathEqualTo("/questions/12345"))
                .withQueryParam("site", equalTo("stackoverflow"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"items\": []}")));

        // ACT
        OffsetDateTime result = stackOverflowClient.fetchLastUpdated("https://stackoverflow.com/questions/12345");

        // ASSERT
        assertThat(result).isNull();
    }

    @Test
    void supports_shouldReturnTrueForValidStackOverflowUrl() {
        // ARRANGE
        String validUrl1 = "https://stackoverflow.com/questions/12345";
        String validUrl2 = "https://stackoverflow.com/questions/12345/";
        String invalidUrl = "https://github.com/owner/repo";

        // ACT
        boolean result1 = stackOverflowClient.supports(validUrl1);
        boolean result2 = stackOverflowClient.supports(validUrl2);
        boolean result3 = stackOverflowClient.supports(invalidUrl);

        // ASSERT
        assertThat(result1).isTrue();
        assertThat(result2).isTrue();
        assertThat(result3).isFalse();
    }
}

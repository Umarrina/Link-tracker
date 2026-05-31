package backend.academy.linktracker.scrapper.resilience;

import backend.academy.linktracker.scrapper.config.RateLimitingConfig;
import backend.academy.linktracker.scrapper.controller.LinkController;
import backend.academy.linktracker.scrapper.service.LinkService;
import backend.academy.linktracker.scrapper.service.mapper.LinkMapper;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Duration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class RateLimitingTest {

    private MockMvc mockMvc;

    @Mock
    private LinkService linkService;
    @Mock
    private LinkMapper linkMapper;

    @BeforeEach
    void setUp() {
        LinkController controller = new LinkController(linkService, linkMapper);

        RateLimiterConfig config = RateLimiterConfig.custom()
            .limitForPeriod(2)
            .limitRefreshPeriod(Duration.ofSeconds(1))
            .timeoutDuration(Duration.ofMillis(100))
            .build();

        RateLimiterRegistry registry = RateLimiterRegistry.of(config);
        RateLimitingConfig.RateLimiterFilter filter =
            new RateLimitingConfig.RateLimiterFilter(registry, config);

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
            .addFilter(filter, "/*")
            .build();
    }

    @Test
    void shouldReturn429WhenRateLimitExceeded() throws Exception {
        for (int i = 0; i < 2; i++) {
            mockMvc.perform(get("/links").header("Tg-Chat-Id", "123"))
                .andExpect(status().isOk());
        }

        mockMvc.perform(get("/links").header("Tg-Chat-Id", "123"))
            .andExpect(status().is(HttpStatus.TOO_MANY_REQUESTS.value()));
    }

}

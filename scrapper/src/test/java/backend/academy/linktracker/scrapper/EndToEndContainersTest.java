package backend.academy.linktracker.scrapper;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.scrapper.dto.request.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import backend.academy.linktracker.scrapper.dto.response.ListLinksResponse;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.MountableFile;

@Testcontainers
public class EndToEndContainersTest {

    private static final Network NETWORK = Network.newNetwork();
    private static final String JAVA_IMAGE = "eclipse-temurin:25-jdk";

    private static final Path PROJECT_ROOT;

    static {
        Path current = Paths.get(System.getProperty("user.dir")).toAbsolutePath();
        if (current.endsWith("scrapper")) {
            PROJECT_ROOT = current.getParent();
        } else {
            PROJECT_ROOT = current;
        }
        System.out.println("PROJECT_ROOT = " + PROJECT_ROOT);
    }

    private static final String SCRAPPER_JAR =
            PROJECT_ROOT.resolve("scrapper/target/scrapper-0.0.1.jar").toString();
    private static final String BOT_JAR =
            PROJECT_ROOT.resolve("bot/target/bot-0.0.1.jar").toString();

    static {
        System.out.println("Scrapper JAR path: " + SCRAPPER_JAR + " exists = " + new File(SCRAPPER_JAR).exists());
        System.out.println("Bot JAR path: " + BOT_JAR + " exists = " + new File(BOT_JAR).exists());
        if (!new File(SCRAPPER_JAR).exists()) {
            throw new RuntimeException("Scrapper JAR not found at " + SCRAPPER_JAR);
        }
        if (!new File(BOT_JAR).exists()) {
            throw new RuntimeException("Bot JAR not found at " + BOT_JAR);
        }
    }

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withNetwork(NETWORK)
            .withNetworkAliases("postgres")
            .withDatabaseName("scrapperdb")
            .withUsername("scrapper")
            .withPassword("scrapper");

    @Container
    static GenericContainer<?> valkey = new GenericContainer<>("valkey/valkey:8.0.1-alpine")
            .withNetwork(NETWORK)
            .withNetworkAliases("valkey")
            .withExposedPorts(6379);

    @Container
    static GenericContainer<?> scrapper = new GenericContainer<>(JAVA_IMAGE)
            .withNetwork(NETWORK)
            .withNetworkAliases("scrapper")
            .withExposedPorts(8081)
            .withCopyFileToContainer(MountableFile.forHostPath(SCRAPPER_JAR), "/app.jar")
            .withCommand("java", "-jar", "/app.jar")
            .withEnv("SPRING_PROFILES_ACTIVE", "test")
            .withEnv("SPRING_DATASOURCE_URL", "jdbc:postgresql://postgres:5432/scrapperdb")
            .withEnv("SPRING_DATASOURCE_USERNAME", "scrapper")
            .withEnv("SPRING_DATASOURCE_PASSWORD", "scrapper")
            .withEnv("SPRING_LIQUIBASE_ENABLED", "true")
            .withEnv("APP_SCHEDULER_INTERVAL", "60000")
            .withEnv("APP_SCHEDULER_BATCH_SIZE", "100")
            .withEnv("APP_SCHEDULER_THREADS", "1")
            .waitingFor(Wait.forHttp("/actuator/health").forStatusCode(200))
            .withStartupTimeout(Duration.ofSeconds(120))
            .dependsOn(postgres, valkey)
            .withEnv("SPRING_CACHE_TYPE", "redis")
            .withEnv("SPRING_DATA_REDIS_HOST", "valkey")
            .withEnv("SPRING_DATA_REDIS_PORT", "6379")
            .withEnv("SPRING_DATA_REDIS_CLUSTER_ENABLED", "false");

    @Container
    static GenericContainer<?> bot = new GenericContainer<>(JAVA_IMAGE)
            .withNetwork(NETWORK)
            .withNetworkAliases("bot")
            .withExposedPorts(8080)
            .withCopyFileToContainer(MountableFile.forHostPath(BOT_JAR), "/app.jar")
            .withCommand("java", "-jar", "/app.jar")
            .withEnv("SCRAPPER_BASE_URL", "http://scrapper:8081")
            .withEnv("TELEGRAM_TOKEN", "dummy_token_for_test")
            .withEnv("SPRING_PROFILES_ACTIVE", "test")
            .waitingFor(Wait.forHttp("/actuator/health").forStatusCode(200))
            .withStartupTimeout(Duration.ofSeconds(120))
            .dependsOn(scrapper);

    private RestTemplate restTemplate = new RestTemplate();
    private String scrapperUrl;
    private String botUrl;

    @BeforeEach
    void setUp() {
        scrapperUrl = "http://" + scrapper.getHost() + ":" + scrapper.getMappedPort(8081);
        botUrl = "http://" + bot.getHost() + ":" + bot.getMappedPort(8080);
    }

    @Test
    void testEndToEnd() {
        Long chatId = 4242L;
        String url = "https://github.com/test/test";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Tg-Chat-Id", String.valueOf(chatId));
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<Void> reg =
                restTemplate.exchange(scrapperUrl + "/tg-chat/{id}", HttpMethod.POST, entity, Void.class, chatId);
        assertThat(reg.getStatusCode().is2xxSuccessful()).isTrue();

        AddLinkRequest request = new AddLinkRequest(url, Set.of("test"), Set.of());
        HttpEntity<AddLinkRequest> postEntity = new HttpEntity<>(request, headers);
        ResponseEntity<LinkResponse> add =
                restTemplate.exchange(scrapperUrl + "/links", HttpMethod.POST, postEntity, LinkResponse.class);
        assertThat(add.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(add.getBody().url()).isEqualTo(url);

        ResponseEntity<ListLinksResponse> list =
                restTemplate.exchange(scrapperUrl + "/links", HttpMethod.GET, entity, ListLinksResponse.class);
        assertThat(list.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(list.getBody().links()).hasSize(1);
    }
}

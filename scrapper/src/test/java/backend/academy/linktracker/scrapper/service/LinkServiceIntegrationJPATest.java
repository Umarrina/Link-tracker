package backend.academy.linktracker.scrapper.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import backend.academy.linktracker.scrapper.IntegrationTestBase;
import backend.academy.linktracker.scrapper.client.LinkChecker;
import backend.academy.linktracker.scrapper.dto.response.LinkResponse;
import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyExistsException;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = "app.access-type=ORM")
@Import(LinkServiceIntegrationJPATest.StubConfig.class)
class LinkServiceIntegrationJPATest extends IntegrationTestBase {

    @Autowired
    private LinkService linkService;

    @Autowired
    private ChatRepository chatRepository;

    @TestConfiguration
    static class StubConfig {
        @Bean
        @Primary
        public LinkChecker stubLinkChecker() {
            return new StubLinkChecker();
        }
    }

    static class StubLinkChecker implements LinkChecker {
        @Override
        public boolean supports(String url) {
            return true;
        }

        @Override
        public Timestamp fetchLastUpdated(String url) {
            return Timestamp.from(Instant.now());
        }
    }

    @Test
    void addLinkAndGet() {
        chatRepository.save(new Chat(100L));
        linkService.addLink(100L, "https://github.com/test/repo", Set.of("test"));
        List<LinkResponse> links = linkService.getLinks(100L, null);
        assertThat(links).hasSize(1);
        assertThat(links.get(0).url()).isEqualTo("https://github.com/test/repo");
    }

    @Test
    void duplicateLinkThrows() {
        chatRepository.save(new Chat(101L));
        linkService.addLink(101L, "https://github.com/dup", Set.of());
        assertThatThrownBy(() -> linkService.addLink(101L, "https://github.com/dup", Set.of()))
                .isInstanceOf(LinkAlreadyExistsException.class);
    }

    @Test
    void removeLinkAndCleanup() {
        chatRepository.save(new Chat(102L));
        linkService.addLink(102L, "https://github.com/todelete", Set.of());
        linkService.removeLink(102L, "https://github.com/todelete");
        assertThat(linkService.getLinks(102L, null)).isEmpty();
    }

    @Test
    void filterByTag() {
        chatRepository.save(new Chat(103L));
        linkService.addLink(103L, "https://github.com/work", Set.of("work"));
        linkService.addLink(103L, "https://github.com/personal", Set.of("home"));
        List<LinkResponse> workLinks = linkService.getLinks(103L, "work");
        assertThat(workLinks).hasSize(1);
        assertThat(workLinks.get(0).url()).contains("work");
    }

    @Test
    void getLinksForNonExistentChatThrows() {
        assertThatThrownBy(() -> linkService.getLinks(999L, null)).isInstanceOf(ChatNotFoundException.class);
    }
}

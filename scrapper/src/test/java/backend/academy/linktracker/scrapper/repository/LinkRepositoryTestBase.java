package backend.academy.linktracker.scrapper.repository;

import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.scrapper.IntegrationTestBase;
import backend.academy.linktracker.scrapper.model.Link;
import java.util.Collection;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.TestPropertySource;

public class LinkRepositoryTestBase extends IntegrationTestBase {
    @Autowired
    protected LinkRepository linkRepository;

    @Test
    void saveAndFindByUrl() {
        Link link = linkRepository.save(new Link("https://github.com/test/link"));
        assertThat(link.getId()).isNotNull();
        var found = linkRepository.findByUrl("https://github.com/test/link");
        assertThat(found).isPresent();
        assertThat(found.get().getUrl()).isEqualTo("https://github.com/test/link");
    }

    @Test
    void existsByUrl() {
        linkRepository.save(new Link("https://github.com/test/exists"));
        assertThat(linkRepository.existsByUrl("https://github.com/test/exists")).isTrue();
        assertThat(linkRepository.existsByUrl("https://nonexistent")).isFalse();
    }

    @Test
    void findAllWithPagination() {
        for (int i = 0; i < 5; i++) {
            linkRepository.save(new Link("https://github.com/test/page" + i));
        }
        Collection<Link> page = linkRepository.findAll(PageRequest.of(0, 3));
        assertThat(page).hasSize(3);
    }

    @Test
    void deleteByUrl() {
        linkRepository.save(new Link("https://github.com/test/todelete"));
        linkRepository.deleteByUrl("https://github.com/test/todelete");
        assertThat(linkRepository.existsByUrl("https://github.com/test/todelete"))
                .isFalse();
    }
}

@TestPropertySource(properties = "app.access-type=SQL")
class LinkRepositorySQLTest extends LinkRepositoryTestBase {}

@TestPropertySource(properties = "app.access-type=ORM")
class LinkRepositoryJPATest extends LinkRepositoryTestBase {}

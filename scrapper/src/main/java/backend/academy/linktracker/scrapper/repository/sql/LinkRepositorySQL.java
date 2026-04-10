package backend.academy.linktracker.scrapper.repository.sql;

import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;

public class LinkRepositorySQL implements LinkRepository {

    private final JdbcTemplate jdbcTemplate;

    public LinkRepositorySQL(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Link save(Link link) {
        jdbcTemplate.update(
                "insert into links (url, last_updated) values (?, ?) on conflict (url) do nothing",
                link.getUrl(),
                link.getLastUpdated());
        Optional<Link> linkSql = findByUrl(link.getUrl());
        if (linkSql.isPresent()) {
            return linkSql.get();
        }
        throw new RuntimeException("Link not found after save: " + link.getUrl());
    }

    @Override
    public Optional<Link> findByUrl(String url) {
        try {
            Long id = jdbcTemplate.queryForObject("select id from links where url = ?", Long.class, url);
            Timestamp lastUpdated = jdbcTemplate.queryForObject(
                    "select last_updated from links where url = ?", Timestamp.class, url);
            Link link = new Link(url);
            link.setId(id);
            link.setLastUpdated(lastUpdated);
            return Optional.of(link);
        } catch (DataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public Collection<Link> findAll(Pageable pageable) {
        int limit = pageable.getPageSize();
        int offset = (int) pageable.getOffset();
        List<Link> links = new ArrayList<>();
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "select id, url, last_updated from links order by id limit ? offset ?", limit, offset);
        for (Map<String, Object> row : rows) {
            Long id = (Long) row.get("id");
            String url = (String) row.get("url");
            Timestamp lastUpdated = (Timestamp) row.get("last_updated");
            Link link = new Link(url);
            link.setId(id);
            link.setLastUpdated(lastUpdated);
            links.add(link);
        }
        return links;
    }

    @Override
    public boolean existsByUrl(String url) {
        try {
            jdbcTemplate.queryForObject("select 1 from links where url = ?", Integer.class, url);
            return true;
        } catch (EmptyResultDataAccessException e) {
            return false;
        }
    }

    @Override
    public void deleteByUrl(String url) {
        jdbcTemplate.update("delete from links where url = ?", url);
    }
}

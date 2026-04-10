package backend.academy.linktracker.scrapper.model;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

public class Link {
    private static final AtomicLong idGenerator = new AtomicLong(0);

    private Long id;
    private final String url;
    private Timestamp lastUpdated;

    public Link(String url) {
        this.id = idGenerator.incrementAndGet();
        this.url = url;
        this.lastUpdated = Timestamp.from(Instant.now());
    }

    public Long getId() {
        return id;
    }

    public String getUrl() {
        return url;
    }

    public Timestamp getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Timestamp lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Link link = (Link) o;
        return url.equals(link.url);
    }

    @Override
    public int hashCode() {
        return Objects.hash(url);
    }

    public void setId(Long id) {
        this.id = id;
    }
}

package backend.academy.linktracker.scrapper.client;

import backend.academy.linktracker.scrapper.dto.response.StackOverflowQuestionResponse;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

public class StackOverflowQuestionResponseWrapper {
    private final StackOverflowQuestionResponse response;

    public StackOverflowQuestionResponseWrapper(StackOverflowQuestionResponse stackOverflowQuestionResponse) {
        this.response = stackOverflowQuestionResponse;
    }

    public Optional<OffsetDateTime> getLastActivityDate() {
        if (response == null || response.items() == null || response.items().isEmpty()) {
            return Optional.empty();
        }
        long timestamp = response.items().get(0).lastActivityDate();
        return Optional.of(OffsetDateTime.ofInstant(Instant.ofEpochSecond(timestamp), ZoneOffset.UTC));
    }
}

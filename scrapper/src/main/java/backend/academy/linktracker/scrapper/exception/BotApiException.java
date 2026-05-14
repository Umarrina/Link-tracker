package backend.academy.linktracker.scrapper.exception;

public class BotApiException extends RuntimeException {
    public BotApiException(String message) {
        super(message);
    }

    public BotApiException(String message, Throwable cause) {
        super(message, cause);
    }
}

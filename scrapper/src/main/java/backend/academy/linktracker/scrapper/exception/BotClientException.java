package backend.academy.linktracker.scrapper.exception;

public class BotClientException extends BotApiException {
    public BotClientException(String message) {
        super(message);
    }

    public BotClientException(String message, Throwable cause) {
        super(message, cause);
    }
}

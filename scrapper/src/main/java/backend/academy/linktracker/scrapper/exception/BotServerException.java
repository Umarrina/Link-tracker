package backend.academy.linktracker.scrapper.exception;

public class BotServerException extends BotApiException {
    public BotServerException(String message) {
        super(message);
    }

    public BotServerException(String message, Throwable cause) {
        super(message, cause);
    }
}

package backend.academy.linktracker.bot.exception;

public class ScrapperApiException extends RuntimeException {
    public ScrapperApiException(String message) {
        super(message);
    }

    public ScrapperApiException(String message, Throwable cause) {
        super(message, cause);
    }
}

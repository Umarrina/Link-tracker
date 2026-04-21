package backend.academy.linktracker.bot.exception;

public class ScrapperServerException extends ScrapperApiException {
    public ScrapperServerException(String message) {
        super(message);
    }

    public ScrapperServerException(String message, Throwable cause) {
        super(message, cause);
    }
}

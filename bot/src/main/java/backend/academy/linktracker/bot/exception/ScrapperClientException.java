package backend.academy.linktracker.bot.exception;

public class ScrapperClientException extends ScrapperApiException {
    public ScrapperClientException(String message) {
        super(message);
    }

    public ScrapperClientException(String message, Throwable cause) {
        super(message, cause);
    }
}

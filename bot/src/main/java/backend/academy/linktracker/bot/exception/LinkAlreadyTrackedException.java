package backend.academy.linktracker.bot.exception;

public class LinkAlreadyTrackedException extends ScrapperClientException {
    public LinkAlreadyTrackedException(String message) {
        super(message);
    }
}

package backend.academy.linktracker.scrapper.exception;

public class UnsupportedLinkException extends RuntimeException {
    public UnsupportedLinkException(String url) {
        super("Link is not supported: " + url);
    }
}

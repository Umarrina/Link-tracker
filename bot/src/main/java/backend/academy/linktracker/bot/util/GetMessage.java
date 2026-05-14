package backend.academy.linktracker.bot.util;

import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

@Component
public class GetMessage {

    private final MessageSource messageSource;

    public GetMessage(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String execute(String code, Object... args) {
        return messageSource.getMessage(code, args, Locale.getDefault());
    }
}

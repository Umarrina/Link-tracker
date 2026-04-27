package backend.academy.linktracker.bot.util;

import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

@Component
public class GetMessage {
    private static MessageSource messageSource;

    @Autowired
    public void setMessageSource(MessageSource messageSource) {
        GetMessage.messageSource = messageSource;
    }

    public static void setTestMessageSource(MessageSource testMessageSource) {
        messageSource = testMessageSource;
    }

    public static String getMessage(String code, Object... args) {
        return messageSource.getMessage(code, args, Locale.getDefault());
    }

    public static String getMessage(String code) {
        return messageSource.getMessage(code, null, Locale.getDefault());
    }
}

package backend.academy.linktracker.bot.command.model;

import java.util.Locale;
import org.springframework.context.MessageSource;

public abstract class BaseCommand implements Command {
    protected final MessageSource messageSource;

    protected BaseCommand(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    protected String getMessage(String code) {
        return messageSource.getMessage(code, null, Locale.getDefault());
    }

    protected String getMessage(String code, Object... args) {
        return messageSource.getMessage(code, args, Locale.getDefault());
    }
}

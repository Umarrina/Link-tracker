package backend.academy.linktracker.bot.command.model;

import org.springframework.context.MessageSource;
import java.util.Locale;

public abstract class BaseCommand implements Command {
    protected final MessageSource messageSource;

    protected BaseCommand(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    protected String getMessage(String code) {
        return messageSource.getMessage(code, null, Locale.getDefault());
    }
}

package backend.academy.linktracker.bot.command.model;

import backend.academy.linktracker.bot.util.GetMessage;
import org.springframework.context.MessageSource;

public abstract class BaseCommand implements Command {
    protected final MessageSource messageSource;
    protected GetMessage getMessage;

    protected BaseCommand(MessageSource messageSource,
                          GetMessage getMessage) {
        this.messageSource = messageSource;
        this.getMessage = getMessage;
    }
}

package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.bot.state.UserStateStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class DialogProcessor {
    private static final Logger log = LoggerFactory.getLogger(DialogProcessor.class);
    private final UserStateStorage userStateStorage;
    private final ScrapperClient scrapperClient;
    private final MessageSource messageSource;

    public DialogProcessor(UserStateStorage userStateStorage,
                           ScrapperClient scrapperClient,
                           MessageSource messageSource) {
        this.userStateStorage = userStateStorage;
        this.scrapperClient = scrapperClient;
        this.messageSource = messageSource;
    }

    public CommandResult process(Long chatId, String message) {
        UserState userState = userStateStorage.getState(chatId);
        if (userState == null || userState == UserState.NONE) {
            return null;
        }

        switch (userState) {
            case WAITING_LINK:
                return processWaitingLink(chatId, message);
            case WAITING_TAG:
                return processWaitingTag(chatId, message);
            case WAITING_UNTRACK_LINK:
                return processWaitingUntrackLink(chatId, message);
            default:
                userStateStorage.setState(chatId, UserState.NONE);
                return new TextCommandResult("Неизвестное состояние. Отмена.");
        }
    }

    private CommandResult processWaitingLink(Long chatId, String message) {
        if (!isValidUrl(message)) {
            return new TextCommandResult(getMessage("command.track.error.invalid_link"));
        }
        userStateStorage.setPendingLink(chatId, message);
        userStateStorage.setState(chatId, UserState.WAITING_TAG);
        return new TextCommandResult(getMessage("command.track.prompt.tags"));
    }

    private CommandResult processWaitingTag(Long chatId, String message) {
        String link = userStateStorage.getPendingLink(chatId);
        if (link == null) {
            userStateStorage.setState(chatId, UserState.NONE);
            return new TextCommandResult(getMessage("command.track.error.no_link"));
        }

        Set<String> tags;
        if ("/skip".equalsIgnoreCase(message.trim())) {
            tags = Set.of();
        } else {
            tags = parseTags(message);
        }

        try {
            scrapperClient.addLink(chatId, link, tags);
            userStateStorage.setState(chatId, UserState.NONE);
            return new TextCommandResult(getMessage("command.track.success"));
        } catch (RuntimeException e) {
            if ("already_tracked".equals(e.getMessage())) {
                return new TextCommandResult(getMessage("command.track.error.already_tracked"));
            }
            log.error("Error adding link", e);
            return new TextCommandResult(getMessage("command.track.error.generic", e.getMessage()));
        }
    }

    private CommandResult processWaitingUntrackLink(Long chatId, String message) {
        if (!isValidUrl(message)) {
            return new TextCommandResult(getMessage("command.untrack.error.invalid_link"));
        }
        try {
            scrapperClient.removeLink(chatId, message);
            userStateStorage.setState(chatId, UserState.NONE);
            return new TextCommandResult(getMessage("command.untrack.success"));
        } catch (Exception e) {
            log.error("Error removing link", e);
            return new TextCommandResult(getMessage("command.untrack.error.generic", e.getMessage()));
        }
    }

    private String getMessage(String code, Object... args) {
        return messageSource.getMessage(code, args, Locale.getDefault());
    }

    private Set<String> parseTags(String input) {
        if (input == null || input.isBlank()) {
            return Set.of();
        }
        String[] parts = input.split(",");
        return Arrays.stream(parts)
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .collect(Collectors.toSet());
    }

    private boolean isValidUrl(String url) {
        try {
            new java.net.URL(url).toURI();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

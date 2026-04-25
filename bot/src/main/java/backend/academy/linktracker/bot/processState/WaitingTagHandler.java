package backend.academy.linktracker.bot.processState;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.command.model.CommandResult;
import backend.academy.linktracker.bot.command.model.TextCommandResult;
import backend.academy.linktracker.bot.exception.LinkAlreadyTrackedException;
import backend.academy.linktracker.bot.service.DialogProcessor;
import backend.academy.linktracker.bot.state.UserState;
import backend.academy.linktracker.bot.state.UserStateStorage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static backend.academy.linktracker.bot.util.GetMessage.getMessage;

public class WaitingTagHandler {
    private static final Logger log = LoggerFactory.getLogger(WaitingTagHandler.class);

    public static CommandResult execute(Long chatId, String message, UserStateStorage userStateStorage, ScrapperClient scrapperClient) {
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
        } catch (LinkAlreadyTrackedException e) {
            return new TextCommandResult(getMessage("command.track.error.already_tracked"));
        } catch (Exception e) {
            log.error("Error adding link", e);
            return new TextCommandResult(getMessage("command.track.error.generic", e.getMessage()));
        }
    }

    private static Set<String> parseTags(String input) {
        if (input == null || input.isBlank()) {
            return Set.of();
        }
        String[] parts = input.split(",");
        return Arrays.stream(parts).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toSet());
    }
}

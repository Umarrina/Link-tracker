package backend.academy.linktracker.bot.state;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import backend.academy.linktracker.bot.controller.UpdateController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class UserStateStorage {
    private static final Logger log = LoggerFactory.getLogger(UserStateStorage.class);
    private static final long DIALOG_TIMEOUT = 300;

    private final Map<Long, UserState> states = new ConcurrentHashMap<>();
    private final Map<Long, String> pendingLink = new ConcurrentHashMap<>();
    private final Map<Long, Instant> lastActivity = new ConcurrentHashMap<>();

    public UserState getState(Long chatId) {
        return states.getOrDefault(chatId, UserState.NONE);
    }

    public void setState(Long chatId, UserState state) {
        if (state == null || state == UserState.NONE) {
            states.remove(chatId);
            pendingLink.remove(chatId);
            lastActivity.remove(chatId);
        } else {
            states.put(chatId, state);
            setLastActivity(chatId);
        }
    }

    public void setPendingLink(Long chatId, String link) {
        pendingLink.put(chatId, link);
    }

    public String getPendingLink(Long chatId) {
        return pendingLink.get(chatId);
    }

    public void setLastActivity(Long chatId) {
        lastActivity.put(chatId, Instant.now());
    }

    @Scheduled(fixedDelay = 60_000)
    public void cleanupStaleDialogs() {
        Instant now = Instant.now();
        lastActivity.entrySet().removeIf(entry -> {
            boolean stale = entry.getValue().plusSeconds(DIALOG_TIMEOUT).isBefore(now);
            if (stale) {
                Long chatId = entry.getKey();
                states.remove(chatId);
                pendingLink.remove(chatId);
                log.info("Cleaned up stale dialog for chat {}", chatId);
            }
            return stale;
        });
    }
}

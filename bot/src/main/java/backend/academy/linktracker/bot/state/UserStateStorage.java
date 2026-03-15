package backend.academy.linktracker.bot.state;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class UserStateStorage {
    private final Map<Long, UserState> states = new ConcurrentHashMap<>();
    private final Map<Long, String> pendingLink = new ConcurrentHashMap<>();

    public UserState getState(Long chatId) {
        return states.getOrDefault(chatId, UserState.NONE);
    }

    public void setState(Long chatId, UserState state) {
        if (state == null || state == UserState.NONE) {
            states.remove(chatId);
            pendingLink.remove(chatId);
        } else {
            states.put(chatId, state);
        }
    }

    public void setPendingLink(Long chatId, String link) {
        pendingLink.put(chatId, link);
    }

    public String getPendingLink(Long chatId) {
        return pendingLink.get(chatId);
    }
}

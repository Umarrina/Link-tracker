package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.client.ScrapperClient;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ChatRegistrationService {
    private static final Logger log = LoggerFactory.getLogger(ChatRegistrationService.class);
    private final ScrapperClient scrapperClient;
    private final Set<Long> registeredChats = ConcurrentHashMap.newKeySet();

    public ChatRegistrationService(ScrapperClient scrapperClient) {
        this.scrapperClient = scrapperClient;
    }

    public void ensureRegistered(Long chatId) {
        if (registeredChats.contains(chatId)) {
            return;
        }
        try {
            scrapperClient.registerChat(chatId);
            registeredChats.add(chatId);
            log.info("Chat {} registered successfully", chatId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to register chat: " + chatId, e);
        }
    }
}

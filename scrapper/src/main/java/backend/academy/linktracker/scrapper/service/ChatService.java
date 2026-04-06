package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import jakarta.transaction.Transactional;
import java.util.Collection;
import org.springframework.stereotype.Service;

@Service
public class ChatService {
    private final ChatRepository chatRepository;
    private final SubscriptionRepository subscriptionRepository;

    public ChatService(ChatRepository chatRepository, SubscriptionRepository subscriptionRepository) {
        this.chatRepository = chatRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @Transactional
    public void register(Long chatId) {
        if (!chatRepository.existsById(chatId)) {
            chatRepository.save(new Chat(chatId));
        }
    }

    @Transactional
    public void delete(Long chatId) {
        chatRepository.findById(chatId).orElseThrow(() -> new ChatNotFoundException(chatId));
        chatRepository.deleteById(chatId);
        subscriptionRepository.deleteByChatId(chatId);
    }

    public Collection<Chat> getAllChats() {
        return chatRepository.findAll();
    }
}

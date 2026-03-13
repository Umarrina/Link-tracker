package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.SubscriptionRepository;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
public class ChatService {
    private final ChatRepository chatRepository;
    private final SubscriptionRepository subscriptionRepository;

    public ChatService(ChatRepository chatRepository, SubscriptionRepository subscriptionRepository) {
        this.chatRepository = chatRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    public void register(Long chatId) {
        if (!chatRepository.existsById(chatId)) {
            chatRepository.save(new Chat(chatId));
        }
    }

    public void delete(Long chatId) {
        Chat chat = chatRepository.findById(chatId)
            .orElseThrow(() -> new ChatNotFoundException(chatId));
        chatRepository.deleteById(chatId);
        subscriptionRepository.deleteByChatId(chatId);
    }

    public Collection<Chat> getAllChats() {
        return chatRepository.findAll();
    }
}

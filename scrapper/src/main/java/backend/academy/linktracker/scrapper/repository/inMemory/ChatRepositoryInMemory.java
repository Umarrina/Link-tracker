package backend.academy.linktracker.scrapper.repository.inMemory;

import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

//@Repository
public class ChatRepositoryInMemory implements ChatRepository {
    private final Map<Long, Chat> chats = new ConcurrentHashMap<>();

    public Optional<Chat> findById(Long id) {
        return Optional.ofNullable(chats.get(id));
    }

    public Chat save(Chat chat) {
        chats.put(chat.getId(), chat);
        return chat;
    }

    public void deleteById(Long id) {
        chats.remove(id);
    }

    public boolean existsById(Long id) {
        return chats.containsKey(id);
    }

    public Collection<Chat> findAll() {
        return chats.values();
    }
}

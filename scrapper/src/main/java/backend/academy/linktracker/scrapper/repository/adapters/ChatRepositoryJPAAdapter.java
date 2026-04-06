package backend.academy.linktracker.scrapper.repository.adapters;

import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.orm.entity.ChatEntity;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.jpa.ChatRepositoryJPA;
import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;

public class ChatRepositoryJPAAdapter implements ChatRepository {

    private final ChatRepositoryJPA chatRepository;

    public ChatRepositoryJPAAdapter(ChatRepositoryJPA chatRepository) {
        this.chatRepository = chatRepository;
    }

    @Override
    public Optional<Chat> findById(Long id) {
        return chatRepository.findById(id).map(entity -> new Chat(entity.getId()));
    }

    @Override
    public Chat save(Chat chat) {
        ChatEntity chatEntity = new ChatEntity(chat.getId());
        chatRepository.save(chatEntity);
        return chat;
    }

    @Override
    public void deleteById(Long id) {
        chatRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return chatRepository.existsById(id);
    }

    @Override
    public Collection<Chat> findAll() {
        return chatRepository.findAll().stream()
                .map(chatEntity -> new Chat(chatEntity.getId()))
                .collect(Collectors.toList());
    }
}

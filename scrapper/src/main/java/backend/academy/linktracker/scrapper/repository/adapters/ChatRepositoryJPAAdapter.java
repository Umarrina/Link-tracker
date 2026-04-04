package backend.academy.linktracker.scrapper.repository.adapters;

import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.jpa.ChatRepositoryJPA;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class ChwtRepositoryJPAAdapter implements ChatRepository {
    private ChatRepositoryJPA  chatRepository;
    @Override
    public Optional<Chat> findById(Long id) {
        return Optional.empty();
    }

    @Override
    public Chat save(Chat chat) {
        return null;
    }

    @Override
    public void deleteById(Long id) {

    }

    @Override
    public boolean existsById(Long id) {
        return false;
    }

    @Override
    public Collection<Chat> findAll() {
        return List.of();
    }
}

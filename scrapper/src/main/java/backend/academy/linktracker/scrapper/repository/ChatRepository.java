package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.model.Chat;
import java.util.Collection;
import java.util.Optional;

public interface ChatRepository {

    Optional<Chat> findById(Long id);

    Chat save(Chat chat);

    void deleteById(Long id);

    boolean existsById(Long id);

    Collection<Chat> findAll();
}

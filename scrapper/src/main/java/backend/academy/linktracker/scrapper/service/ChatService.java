package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.repository.RepositoryFacade;
import java.util.Collection;
import org.springframework.stereotype.Service;

@Service
public class ChatService {
    private final RepositoryFacade repositoryFacade;

    public ChatService(RepositoryFacade repositoryFacade) {
        this.repositoryFacade = repositoryFacade;
    }

    public void register(Long chatId) {
        if (!repositoryFacade.existsById(chatId)) {
            repositoryFacade.save(new Chat(chatId));
        }
    }

    public void delete(Long chatId) {
        repositoryFacade.findById(chatId).orElseThrow(() -> new ChatNotFoundException(chatId));
        repositoryFacade.deleteById(chatId);
        repositoryFacade.deleteByChatId(chatId);
    }

    public Collection<Chat> getAllChats() {
        return repositoryFacade.findAllChats();
    }
}

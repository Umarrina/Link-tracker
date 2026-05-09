package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.exception.ChatNotFoundException;
import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.repository.RepositoryFacade;
import backend.academy.linktracker.scrapper.service.mapper.ChatMapper;
import backend.academy.linktracker.scrapper.service.model.ChatServiceData;
import java.util.Collection;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatService {

    private final RepositoryFacade repositoryFacade;
    private final ChatMapper mapper;

    public ChatService(RepositoryFacade repositoryFacade, ChatMapper mapper) {
        this.repositoryFacade = repositoryFacade;
        this.mapper = mapper;
    }

    @Transactional
    public void register(Long chatId) {
        if (!repositoryFacade.existsById(chatId)) {
            repositoryFacade.save(new Chat(chatId));
        }
    }

    @Transactional
    public void delete(Long chatId) {
        repositoryFacade.findById(chatId).orElseThrow(() -> new ChatNotFoundException(chatId));
        repositoryFacade.deleteById(chatId);
        repositoryFacade.deleteByChatId(chatId);
    }

    public Collection<ChatServiceData> getAllChats() {
        return repositoryFacade.findAllChats().stream().map(mapper::toDomain).collect(Collectors.toList());
    }
}

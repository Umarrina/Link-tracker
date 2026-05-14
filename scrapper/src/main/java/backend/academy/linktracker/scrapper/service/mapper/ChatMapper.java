package backend.academy.linktracker.scrapper.service.mapper;

import backend.academy.linktracker.scrapper.model.Chat;
import backend.academy.linktracker.scrapper.service.model.ChatServiceData;
import org.springframework.stereotype.Component;

@Component
public class ChatMapper {

    public ChatServiceData toDomain(Chat entity) {
        return new ChatServiceData(entity.id());
    }

    public Chat toEntity(ChatServiceData data) {
        return new Chat(data.id());
    }
}

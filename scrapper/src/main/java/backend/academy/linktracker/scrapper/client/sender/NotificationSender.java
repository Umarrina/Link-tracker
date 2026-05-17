package backend.academy.linktracker.scrapper.client.sender;

import backend.academy.linktracker.scrapper.dto.request.LinkUpdateRequest;

public interface NotificationSender {
    void send(LinkUpdateRequest update);
}

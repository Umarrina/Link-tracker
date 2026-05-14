package backend.academy.linktracker.scrapper.orm.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "subscriptions")
@Getter
@Setter
@NoArgsConstructor
public class SubscriptionEntity {
    @EmbeddedId
    private SubscriptionId id;

    @ManyToOne
    @MapsId("chatId")
    @JoinColumn(name = "chat_id")
    private ChatEntity chatEntity;

    @ManyToOne
    @MapsId("linkId")
    @JoinColumn(name = "link_id")
    private LinkEntity linkEntity;

    public SubscriptionEntity(ChatEntity chatEntity, LinkEntity linkEntity) {
        this.chatEntity = chatEntity;
        this.linkEntity = linkEntity;
        this.id = new SubscriptionId(chatEntity.getId(), linkEntity.getId());
    }

    public LinkEntity getLink() {
        return linkEntity;
    }
}

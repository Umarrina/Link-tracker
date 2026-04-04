package backend.academy.linktracker.scrapper.orm.entity;

import jakarta.persistence.Column;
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
@Table(name = "link_tags")
@NoArgsConstructor
@Getter
@Setter
public class LinkTag {
    @EmbeddedId
    private LinkTagId id;

    @ManyToOne
    @MapsId("subscriptionChatId")
    @JoinColumn(name = "subscription_chat_id")
    private ChatEntity chatEntity;

    @ManyToOne
    @MapsId("subscriptionLinkId")
    @JoinColumn(name = "subscription_link_id")
    private LinkEntity linkEntity;

    @Column(name = "tag", insertable = false, updatable = false)
    private String tag;

    public LinkTag(ChatEntity chatEntity, LinkEntity linkEntity, String tag) {
        this.chatEntity = chatEntity;
        this.linkEntity = linkEntity;
        this.tag = tag;
        this.id = new LinkTagId(chatEntity.getId(), linkEntity.getId(), tag);
    }
}

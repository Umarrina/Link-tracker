package backend.academy.linktracker.scrapper.orm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class LinkTagId implements Serializable {

    @Column(name = "subscription_chat_id")
    private Long subscriptionChatId;

    @Column(name = "subscription_link_id")
    private Long subscriptionLinkId;

    @Column(name = "tag")
    private String tag;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LinkTagId that = (LinkTagId) o;
        return Objects.equals(subscriptionChatId, that.subscriptionChatId)
                && Objects.equals(subscriptionLinkId, that.subscriptionLinkId)
                && Objects.equals(tag, that.tag);
    }

    @Override
    public int hashCode() {
        return Objects.hash(subscriptionChatId, subscriptionLinkId, tag);
    }
}

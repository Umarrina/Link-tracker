package backend.academy.linktracker.scrapper.orm.entity;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class LinkTagId implements Serializable {
    private Long subcriptionChatId;
    private Long subscriptionLinkId;
    private String tag;
}

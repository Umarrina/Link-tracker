package backend.academy.linktracker.scrapper.orm.entity;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class LinkTagId implements Serializable {
    private Long subscriptionChatId;
    private Long subscriptionLinkId;
    private String tag;
}


CREATE TABLE IF NOT EXISTS chats (
    id BIGINT PRIMARY KEY
);

CREATE TABLE IF NOT EXISTS links (
    id BIGSERIAL PRIMARY KEY,
    url VARCHAR(2048) NOT NULL UNIQUE,
    last_updated TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS subscriptions (
                                             chat_id BIGINT NOT NULL,
                                             link_id BIGINT NOT NULL,
                                             PRIMARY KEY (chat_id, link_id),
    FOREIGN KEY (chat_id) REFERENCES chats(id) ON DELETE CASCADE,
    FOREIGN KEY (link_id) REFERENCES links(id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS link_tags (
    subscription_chat_id BIGINT NOT NULL,
    subscription_link_id BIGINT NOT NULL,
    tag VARCHAR(255) NOT NULL,
    PRIMARY KEY (subscription_chat_id, subscription_link_id),
    FOREIGN KEY (subscription_chat_id, subscription_link_id)
    REFERENCES subscriptions(chat_id, link_id) ON DELETE CASCADE
);

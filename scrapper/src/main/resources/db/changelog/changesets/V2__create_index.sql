CREATE INDEX IF NOT EXISTS idx_links_url ON links(url);

CREATE INDEX IF NOT EXISTS idx_subscription_chat_id ON subscriptions(chat_id);
CREATE INDEX IF NOT EXISTS idx_subscription_link_id ON subscriptions(link_id);

CREATE INDEX IF NOT EXISTS idx_link_tags_chat_links ON link_tags(subscription_chat_id, subscription_link_id);

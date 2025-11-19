CREATE TABLE IF NOT EXISTS click_events (
    id SERIAL PRIMARY KEY,
    link_id INTEGER NOT NULL,
    clicked_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    user_agent VARCHAR(512),
    FOREIGN KEY (link_id) REFERENCES links(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_link_id ON click_events(link_id);
CREATE INDEX IF NOT EXISTS idx_clicked_at ON click_events(clicked_at);


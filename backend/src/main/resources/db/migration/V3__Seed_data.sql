-- Seed data for testing and demonstration
INSERT INTO links (slug, target_url, created_at) VALUES
    ('google', 'https://www.google.com', CURRENT_TIMESTAMP - INTERVAL '7 days'),
    ('github', 'https://www.github.com', CURRENT_TIMESTAMP - INTERVAL '5 days'),
    ('stackoverflow', 'https://stackoverflow.com', CURRENT_TIMESTAMP - INTERVAL '3 days')
ON CONFLICT (slug) DO NOTHING;

-- Seed some click events for analytics demonstration
INSERT INTO click_events (link_id, clicked_at, user_agent) VALUES
    (1, CURRENT_TIMESTAMP - INTERVAL '6 days' + INTERVAL '2 hours', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36'),
    (1, CURRENT_TIMESTAMP - INTERVAL '5 days' + INTERVAL '3 hours', 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36'),
    (1, CURRENT_TIMESTAMP - INTERVAL '4 days' + INTERVAL '1 hour', 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36'),
    (1, CURRENT_TIMESTAMP - INTERVAL '3 days' + INTERVAL '5 hours', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36'),
    (1, CURRENT_TIMESTAMP - INTERVAL '2 days' + INTERVAL '2 hours', 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36'),
    (1, CURRENT_TIMESTAMP - INTERVAL '1 day' + INTERVAL '4 hours', 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36'),
    (1, CURRENT_TIMESTAMP - INTERVAL '6 hours', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36'),
    (2, CURRENT_TIMESTAMP - INTERVAL '4 days' + INTERVAL '2 hours', 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36'),
    (2, CURRENT_TIMESTAMP - INTERVAL '3 days' + INTERVAL '3 hours', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36'),
    (2, CURRENT_TIMESTAMP - INTERVAL '2 days' + INTERVAL '1 hour', 'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36'),
    (2, CURRENT_TIMESTAMP - INTERVAL '1 day' + INTERVAL '5 hours', 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36'),
    (3, CURRENT_TIMESTAMP - INTERVAL '2 days' + INTERVAL '2 hours', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36'),
    (3, CURRENT_TIMESTAMP - INTERVAL '1 day' + INTERVAL '3 hours', 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36')
ON CONFLICT DO NOTHING;


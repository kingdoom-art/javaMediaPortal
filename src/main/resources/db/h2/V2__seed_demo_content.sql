INSERT INTO articles (title, body, author, publication_date) VALUES
    ('Media portal launch', 'Our portal is now available.', 'Editorial team', DATE '2026-01-10'),
    ('New video collection', 'A selection of new videos.', 'Anna Ivanova', DATE '2026-02-15'),
    ('Podcast season', 'Meet the hosts of our podcasts.', 'Media team', DATE '2026-03-20');

INSERT INTO videos (title, url, duration_seconds) VALUES
    ('Portal introduction', 'https://example.com/videos/intro', 120),
    ('Studio tour', 'https://example.com/videos/studio', 240),
    ('Interview', 'https://example.com/videos/interview', 600);

INSERT INTO podcasts (title) VALUES
    ('Technology today'),
    ('Culture talks'),
    ('Science weekly');

INSERT INTO podcast_episodes (podcast_id, episode_number, title, audio_url, duration_seconds) VALUES
    ((SELECT id FROM podcasts WHERE title = 'Technology today'), 1, 'First steps', 'https://example.com/audio/tech-1.mp3', 900),
    ((SELECT id FROM podcasts WHERE title = 'Technology today'), 2, 'What is next', 'https://example.com/audio/tech-2.mp3', 1020),
    ((SELECT id FROM podcasts WHERE title = 'Culture talks'), 1, 'Art and media', 'https://example.com/audio/culture-1.mp3', 780),
    ((SELECT id FROM podcasts WHERE title = 'Science weekly'), 1, 'Space news', 'https://example.com/audio/science-1.mp3', 840);

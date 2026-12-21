INSERT INTO articles (id, title, body, author, publication_date) VALUES
    (RANDOM_UUID(), 'Media portal launch', 'Our portal is now available.', 'Editorial team', DATE '2026-01-10'),
    (RANDOM_UUID(), 'New video collection', 'A selection of new videos.', 'Anna Ivanova', DATE '2026-02-15'),
    (RANDOM_UUID(), 'Podcast season', 'Meet the hosts of our podcasts.', 'Media team', DATE '2026-03-20');

INSERT INTO videos (id, title, url, duration_seconds) VALUES
    (RANDOM_UUID(), 'Portal introduction', 'https://example.com/videos/intro', 120),
    (RANDOM_UUID(), 'Studio tour', 'https://example.com/videos/studio', 240),
    (RANDOM_UUID(), 'Interview', 'https://example.com/videos/interview', 600);

INSERT INTO podcasts (id, title) VALUES
    (RANDOM_UUID(), 'Technology today'),
    (RANDOM_UUID(), 'Culture talks'),
    (RANDOM_UUID(), 'Science weekly');

INSERT INTO podcast_episodes (id, podcast_id, episode_number, title, audio_url, duration_seconds) VALUES
    (RANDOM_UUID(), (SELECT id FROM podcasts WHERE title = 'Technology today'), 1, 'First steps', 'https://example.com/audio/tech-1.mp3', 900),
    (RANDOM_UUID(), (SELECT id FROM podcasts WHERE title = 'Technology today'), 2, 'What is next', 'https://example.com/audio/tech-2.mp3', 1020),
    (RANDOM_UUID(), (SELECT id FROM podcasts WHERE title = 'Culture talks'), 1, 'Art and media', 'https://example.com/audio/culture-1.mp3', 780),
    (RANDOM_UUID(), (SELECT id FROM podcasts WHERE title = 'Science weekly'), 1, 'Space news', 'https://example.com/audio/science-1.mp3', 840);

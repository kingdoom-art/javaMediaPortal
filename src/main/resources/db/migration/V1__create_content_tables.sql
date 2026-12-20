CREATE TABLE articles (
    id UUID PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    body TEXT NOT NULL,
    author VARCHAR(255) NOT NULL,
    publication_date DATE NOT NULL
);

CREATE TABLE videos (
    id UUID PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    url VARCHAR(2048) NOT NULL,
    duration_seconds INTEGER NOT NULL CHECK (duration_seconds > 0)
);

CREATE TABLE podcasts (
    id UUID PRIMARY KEY,
    title VARCHAR(255) NOT NULL
);

CREATE TABLE podcast_episodes (
    id UUID PRIMARY KEY,
    podcast_id UUID NOT NULL REFERENCES podcasts(id),
    episode_number INTEGER NOT NULL CHECK (episode_number > 0),
    title VARCHAR(255) NOT NULL,
    audio_url VARCHAR(2048) NOT NULL,
    duration_seconds INTEGER NOT NULL CHECK (duration_seconds > 0),
    CONSTRAINT uk_podcast_episode_number UNIQUE (podcast_id, episode_number)
);

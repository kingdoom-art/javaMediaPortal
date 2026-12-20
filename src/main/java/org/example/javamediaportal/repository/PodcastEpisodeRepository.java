package org.example.javamediaportal.repository;

import org.example.javamediaportal.entity.PodcastEpisode;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface PodcastEpisodeRepository extends JpaRepository<PodcastEpisode, UUID> {
    boolean existsByPodcastIdAndEpisodeNumber(UUID podcastId, Integer episodeNumber);
}

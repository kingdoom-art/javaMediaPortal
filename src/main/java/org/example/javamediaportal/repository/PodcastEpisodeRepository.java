package org.example.javamediaportal.repository;

import org.example.javamediaportal.entity.PodcastEpisode;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PodcastEpisodeRepository extends JpaRepository<PodcastEpisode, Long> {
    boolean existsByPodcastIdAndEpisodeNumber(Long podcastId, Integer episodeNumber);
}

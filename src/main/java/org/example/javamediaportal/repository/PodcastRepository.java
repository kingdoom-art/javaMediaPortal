package org.example.javamediaportal.repository;

import org.example.javamediaportal.entity.Podcast;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PodcastRepository extends JpaRepository<Podcast, Long> {
}

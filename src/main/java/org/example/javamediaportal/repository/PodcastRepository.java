package org.example.javamediaportal.repository;

import org.example.javamediaportal.entity.Podcast;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface PodcastRepository extends JpaRepository<Podcast, UUID> {
}

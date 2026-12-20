package org.example.javamediaportal.repository;

import org.example.javamediaportal.entity.Video;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface VideoRepository extends JpaRepository<Video, UUID> {
}

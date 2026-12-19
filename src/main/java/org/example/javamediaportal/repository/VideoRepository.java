package org.example.javamediaportal.repository;

import org.example.javamediaportal.entity.Video;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VideoRepository extends JpaRepository<Video, Long> {
}

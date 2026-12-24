package org.example.javamediaportal.service;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.example.javamediaportal.api.dto.request.VideoRequest;
import org.example.javamediaportal.api.dto.responce.VideoResponse;
import org.example.javamediaportal.entity.Video;
import org.example.javamediaportal.repository.VideoRepository;
import org.example.javamediaportal.service.exception.ContentNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VideoService {
    private final VideoRepository repository;

    @Transactional
    public VideoResponse create(VideoRequest request) {
        Video video = new Video();
        updateFields(video, request);

        return toResponse(repository.save(video));
    }

    public VideoResponse get(UUID id) {
        return toResponse(find(id));
    }

    public List<VideoResponse> list() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public VideoResponse update(UUID id, VideoRequest request) {
        Video video = find(id);
        updateFields(video, request);

        return toResponse(video);
    }

    @Transactional
    public void delete(UUID id) {
        repository.delete(find(id));
    }

    private Video find(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ContentNotFoundException("Video", id));
    }

    private void updateFields(Video video, VideoRequest request) {
        video.setTitle(request.title());
        video.setUrl(request.url());
        video.setDurationSeconds(request.durationSeconds());
    }

    private VideoResponse toResponse(Video video) {
        return new VideoResponse(video.getId(), video.getTitle(), video.getUrl(), video.getDurationSeconds());
    }
}

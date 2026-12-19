package org.example.javamediaportal.api.controller;

import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.example.javamediaportal.api.dto.request.EpisodeRequest;
import org.example.javamediaportal.api.dto.request.MoveEpisodeRequest;
import org.example.javamediaportal.api.dto.responce.EpisodeResponse;
import org.example.javamediaportal.service.PodcastEpisodeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/podcasts/{podcastId}/episodes")
public class PodcastEpisodeController {
    private final PodcastEpisodeService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EpisodeResponse add(@PathVariable Long podcastId, @Valid @RequestBody EpisodeRequest request) {
        return service.add(podcastId, request);
    }

    @DeleteMapping("/{episodeId}")
    public ResponseEntity<Void> delete(@PathVariable Long podcastId, @PathVariable Long episodeId) {
        service.delete(podcastId, episodeId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{episodeId}/podcast")
    public EpisodeResponse move(@PathVariable Long podcastId, @PathVariable Long episodeId,
                                @Valid @RequestBody MoveEpisodeRequest request) {
        return service.move(podcastId, episodeId, request.targetPodcastId());
    }
}

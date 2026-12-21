package org.example.javamediaportal.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.example.javamediaportal.api.dto.request.EpisodeRequest;
import org.example.javamediaportal.api.dto.responce.EpisodeResponse;
import org.example.javamediaportal.api.dto.request.PodcastRequest;
import org.example.javamediaportal.api.dto.responce.PodcastResponse;
import org.example.javamediaportal.entity.Podcast;
import org.example.javamediaportal.entity.PodcastEpisode;
import org.example.javamediaportal.repository.PodcastRepository;
import org.example.javamediaportal.service.exception.ContentNotFoundException;
import org.example.javamediaportal.service.exception.DuplicateEpisodeNumberException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PodcastService {
    private final PodcastRepository repository;

    @Transactional
    public PodcastResponse create(PodcastRequest request) {
        validateNumbers(request);

        Podcast podcast = new Podcast();
        updateFields(podcast, request);

        return toResponse(repository.save(podcast));
    }

    public PodcastResponse get(UUID id) {
        return toResponse(find(id));
    }

    public List<PodcastResponse> list() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public PodcastResponse update(UUID id, PodcastRequest request) {
        validateNumbers(request);

        Podcast podcast = find(id);
        podcast.clearEpisodes();
        repository.flush(); //обновить эпизоды не получится, если в бд они будут

        updateFields(podcast, request);
        repository.flush();

        return toResponse(podcast);
    }

    @Transactional
    public void delete(UUID id) {
        repository.delete(find(id));
    }

    private Podcast find(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ContentNotFoundException("Podcast", id));
    }

    //проверка номеров подкастов на дубли
    private void validateNumbers(PodcastRequest request) {
        Set<Integer> num = new HashSet<>();

        for (EpisodeRequest episode : request.episodes()) {
            if (episode != null && !num.add(episode.episodeNumber())) {
                throw new DuplicateEpisodeNumberException(episode.episodeNumber());
            }
        }
    }

    private void updateFields(Podcast podcast, PodcastRequest request) {
        podcast.setTitle(request.title());
        podcast.clearEpisodes();

        //заполнение списка эпизодов
        for (EpisodeRequest item : request.episodes()) {
            PodcastEpisode episode = new PodcastEpisode();
            episode.setEpisodeNumber(item.episodeNumber());
            episode.setTitle(item.title());
            episode.setAudioUrl(item.audioUrl());
            episode.setDurationSeconds(item.durationSeconds());
            podcast.addEpisode(episode);
        }
    }

    private PodcastResponse toResponse(Podcast podcast) {
        List<EpisodeResponse> episodes = podcast.getEpisodes().stream()
                .sorted(java.util.Comparator.comparing(PodcastEpisode::getEpisodeNumber))
                .map(episode -> new EpisodeResponse(episode.getId(), episode.getEpisodeNumber(),
                        episode.getTitle(), episode.getAudioUrl(), episode.getDurationSeconds()))
                .toList();
        return new PodcastResponse(podcast.getId(), podcast.getTitle(), episodes);
    }
}

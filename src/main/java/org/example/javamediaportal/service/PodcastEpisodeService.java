package org.example.javamediaportal.service;

import lombok.RequiredArgsConstructor;
import org.example.javamediaportal.api.dto.request.EpisodeRequest;
import org.example.javamediaportal.api.dto.responce.EpisodeResponse;
import org.example.javamediaportal.entity.Podcast;
import org.example.javamediaportal.entity.PodcastEpisode;
import org.example.javamediaportal.repository.PodcastEpisodeRepository;
import org.example.javamediaportal.repository.PodcastRepository;
import org.example.javamediaportal.service.exception.ContentNotFoundException;
import org.example.javamediaportal.service.exception.DuplicateEpisodeNumberException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PodcastEpisodeService {
    private final PodcastRepository podcastRepository;
    private final PodcastEpisodeRepository episodeRepository;

    @Transactional
    public EpisodeResponse add(Long podcastId, EpisodeRequest request) {
        //проверяем целевой подкаст и наличия в нем эпизода с указанным номером
        Podcast podcast = findPodcast(podcastId);
        checkNumber(podcastId, request.episodeNumber());

        //создаем эпизод
        PodcastEpisode episode = new PodcastEpisode();
        episode.setEpisodeNumber(request.episodeNumber());
        episode.setTitle(request.title());
        episode.setAudioUrl(request.audioUrl());
        episode.setDurationSeconds(request.durationSeconds());
        episode.setPodcast(podcast);

        return toResponse(episodeRepository.saveAndFlush(episode));
    }

    @Transactional
    public void delete(Long podcastId, Long episodeId) {
        PodcastEpisode episode = findEpisode(podcastId, episodeId);
        episodeRepository.delete(episode);
    }

    @Transactional
    public EpisodeResponse move(Long podcastId, Long episodeId, Long targetPodcastId) {
        PodcastEpisode episode = findEpisode(podcastId, episodeId);

        //при совпадении назначения и сходных данных - выходим
        if (podcastId.equals(targetPodcastId)) {
            return toResponse(episode);
        }

        //перемещаем эпизод между подкастами при возможности
        Podcast target = findPodcast(targetPodcastId);
        checkNumber(targetPodcastId, episode.getEpisodeNumber());
        episode.setPodcast(target);

        episodeRepository.flush();
        return toResponse(episode);
    }

    //поист подкаста с возвращением ошибки при остаутсвии значений
    private Podcast findPodcast(Long id) {
        return podcastRepository.findById(id).orElseThrow(() -> new ContentNotFoundException("Podcast", id));
    }

    //поиск эпизода с возвращением ошибки
    private PodcastEpisode findEpisode(Long podcastId, Long episodeId) {
        PodcastEpisode episode = episodeRepository.findById(episodeId)
                .orElseThrow(() -> new ContentNotFoundException("PodcastEpisode", episodeId));

        //проверяем, что найденный эпизод принадлежит запрошенному подкасту
        if (!episode.getPodcast().getId().equals(podcastId)) {
            throw new ContentNotFoundException("PodcastEpisode", episodeId);
        }
        return episode;
    }

    //проверка валидности номера эпизода
    private void checkNumber(Long podcastId, Integer episodeNumber) {
        if (episodeRepository.existsByPodcastIdAndEpisodeNumber(podcastId, episodeNumber)) {
            throw new DuplicateEpisodeNumberException(episodeNumber);
        }
    }

    private EpisodeResponse toResponse(PodcastEpisode episode) {
        return new EpisodeResponse(episode.getId(), episode.getEpisodeNumber(), episode.getTitle(),
                episode.getAudioUrl(), episode.getDurationSeconds());
    }
}

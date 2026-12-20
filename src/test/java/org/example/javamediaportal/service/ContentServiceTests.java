package org.example.javamediaportal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.example.javamediaportal.api.dto.request.ArticleRequest;
import org.example.javamediaportal.api.dto.request.EpisodeRequest;
import org.example.javamediaportal.api.dto.request.PodcastRequest;
import org.example.javamediaportal.api.dto.request.VideoRequest;
import org.example.javamediaportal.entity.Article;
import org.example.javamediaportal.entity.Podcast;
import org.example.javamediaportal.entity.Video;
import org.example.javamediaportal.repository.ArticleRepository;
import org.example.javamediaportal.repository.PodcastRepository;
import org.example.javamediaportal.repository.VideoRepository;
import org.example.javamediaportal.service.exception.ContentNotFoundException;
import org.example.javamediaportal.service.exception.DuplicateEpisodeNumberException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContentServiceTests {

    @Mock ArticleRepository articleRepository;
    @Mock VideoRepository videoRepository;
    @Mock PodcastRepository podcastRepository;
    @InjectMocks ArticleService articleService;
    @InjectMocks VideoService videoService;
    @InjectMocks PodcastService podcastService;

    @Test
    void articleUpdateChangesFieldsTest() {
        Article article = new Article();
        when(articleRepository.findById(1L)).thenReturn(Optional.of(article));

        var result = articleService.update(1L, new ArticleRequest("Updated", "Text", "Editor", LocalDate.of(2026, 12, 19)));

        assertEquals("Updated", result.title());
        assertEquals("Editor", article.getAuthor());
    }

    @Test
    void videoCreatePersistsFieldsTest() {
        when(videoRepository.save(any(Video.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = videoService.create(new VideoRequest("Clip", "https://test.test/video", 90));
        assertEquals(90, response.durationSeconds());

        verify(videoRepository).save(any(Video.class));
    }

    @Test
    void missingContentThrowsExceptionTest() {
        when(articleRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(ContentNotFoundException.class, () -> articleService.get(404L));
    }

    @Test
    void podcastRejectsDuplicateEpisodeNumbersTest() {
        var episode = new EpisodeRequest(1, "Pilot", "https://test.test/test.mp3", 30);
        var request = new PodcastRequest("Show", List.of(episode, episode));

        assertThrows(DuplicateEpisodeNumberException.class, () -> podcastService.create(request));
    }

    @Test
    void articleCreateMapsFieldsAndPersistsTest() {
        when(articleRepository.save(any(Article.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var request = new ArticleRequest("First", "Text", "Editor", LocalDate.of(2026, 12, 19));
        var response = articleService.create(request);

        assertEquals("First", response.title());
        assertEquals("Text", response.body());
        assertEquals(request.publicationDate(), response.publicationDate());

        verify(articleRepository).save(any(Article.class));
    }

    @Test
    void articleListAndDeleteExistingTest() {
        Article article = new Article();
        article.setId(1L);
        article.setTitle("First");

        when(articleRepository.findAll()).thenReturn(List.of(article));
        when(articleRepository.findById(1L)).thenReturn(Optional.of(article));

        assertEquals("First", articleService.list().get(0).title());
        articleService.delete(1L);

        verify(articleRepository).delete(article);
    }

    @Test
    void videoGetUpdateAndDeleteExistingTest() {
        Video video = new Video();
        video.setId(2L);
        video.setTitle("Clip");

        when(videoRepository.findById(2L)).thenReturn(Optional.of(video));
        assertEquals("Clip", videoService.get(2L).title());

        var response = videoService.update(2L, new VideoRequest("New clip", "https://test.test/new", 180));
        assertEquals(180, response.durationSeconds());
        assertEquals("https://example.com/new", video.getUrl());

        videoService.delete(2L);

        verify(videoRepository).delete(video);
    }

    @Test
    void missingVideoAndPodcastCannotBeModifiedTest() {
        assertThrows(ContentNotFoundException.class, () -> videoService.update(404L, new VideoRequest("Clip", "https://test.test/video", 90)));
        assertThrows(ContentNotFoundException.class, () -> videoService.delete(404L));
        assertThrows(ContentNotFoundException.class, () -> podcastService.delete(404L));

        verify(videoRepository, never()).delete(any(Video.class));
        verify(podcastRepository, never()).delete(any(Podcast.class));
    }

    @Test
    void podcastCreateSortsEpisodesAndMaintainsRelationshipTset() {
        when(podcastRepository.save(any(Podcast.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var first = new EpisodeRequest(1, "First", "https://test.test/test1.mp3", 30);
        var second = new EpisodeRequest(2, "Second", "https://test.test/test2.mp3", 45);
        var response = podcastService.create(new PodcastRequest("Show", List.of(second, first)));

        assertEquals(List.of(1, 2), response.episodes().stream().map(episode -> episode.episodeNumber()).toList());
        assertEquals("Show", response.title());

        ArgumentCaptor<Podcast> saved = ArgumentCaptor.forClass(Podcast.class);
        verify(podcastRepository).save(saved.capture());

        assertTrue(saved.getValue().getEpisodes().stream()
                .allMatch(episode -> episode.getPodcast() == saved.getValue())
        );
    }

    @Test
    void podcastDuplicateDoesNotSaveTest() {
        var episode = new EpisodeRequest(1, "Pilot", "https://test.test/test.mp3", 30);

        assertThrows(DuplicateEpisodeNumberException.class,
                () -> podcastService.create(new PodcastRequest("Show", List.of(episode, episode))));
        verify(podcastRepository, never()).save(any(Podcast.class));
    }

    @Test
    void podcastUpdateMaintainsEpisodeRelationshipTest() {
        Podcast podcast = new Podcast();
        when(podcastRepository.findById(1L)).thenReturn(Optional.of(podcast));

        var episode = new EpisodeRequest(2, "Next", "https://test.test/test.mp3", 45);
        podcastService.update(1L, new PodcastRequest("Show", List.of(episode)));

        assertEquals(1, podcast.getEpisodes().size());
        assertTrue(podcast.getEpisodes().get(0).getPodcast() == podcast);

        verify(podcastRepository, times(2)).flush();
    }
}

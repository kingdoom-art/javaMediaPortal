package org.example.javamediaportal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.example.javamediaportal.api.dto.request.EpisodeRequest;
import org.example.javamediaportal.entity.Podcast;
import org.example.javamediaportal.entity.PodcastEpisode;
import org.example.javamediaportal.repository.PodcastEpisodeRepository;
import org.example.javamediaportal.repository.PodcastRepository;
import org.example.javamediaportal.service.exception.ContentNotFoundException;
import org.example.javamediaportal.service.exception.DuplicateEpisodeNumberException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PodcastEpisodeServiceTests {


    @Mock PodcastRepository podcasts;
    @Mock PodcastEpisodeRepository episodes;
    @InjectMocks PodcastEpisodeService service;

    @Test
    void movingChangesOwningSideWithoutDeletingEpisodeTest() {
        Podcast source = new Podcast();
        source.setId(1L);

        Podcast target = new Podcast();
        target.setId(2L);

        PodcastEpisode episode = new PodcastEpisode();
        episode.setId(10L);
        episode.setPodcast(source);
        episode.setEpisodeNumber(3);

        when(episodes.findById(10L)).thenReturn(Optional.of(episode));
        when(podcasts.findById(2L)).thenReturn(Optional.of(target));

        assertEquals(10L, service.move(1L, 10L, 2L).id());
        assertSame(target, episode.getPodcast());

        verify(episodes).flush();
        verify(episodes, never()).delete(episode);
    }

    @Test
    void duplicateNumberDoesNotMoveEpisodeTest() {
        Podcast source = new Podcast();
        source.setId(1L);

        Podcast target = new Podcast();
        target.setId(2L);

        PodcastEpisode episode = new PodcastEpisode();
        episode.setPodcast(source);
        episode.setEpisodeNumber(1);

        when(episodes.findById(10L)).thenReturn(Optional.of(episode));
        when(podcasts.findById(2L)).thenReturn(Optional.of(target));
        when(episodes.existsByPodcastIdAndEpisodeNumber(2L, 1)).thenReturn(true);

        assertThrows(DuplicateEpisodeNumberException.class, () -> service.move(1L, 10L, 2L));
        assertSame(source, episode.getPodcast());
    }

    @Test
    void addPersistsEpisodeWithOwnerTest() {
        Podcast podcast = new Podcast();
        podcast.setId(1L);

        when(podcasts.findById(1L)).thenReturn(Optional.of(podcast));
        when(episodes.saveAndFlush(any(PodcastEpisode.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.add(1L, new EpisodeRequest(3, "Pilot", "https://test.test/test.mp3", 60));
        assertEquals(3, response.episodeNumber());
        assertEquals("Pilot", response.title());

        ArgumentCaptor<PodcastEpisode> saved = ArgumentCaptor.forClass(PodcastEpisode.class);
        verify(episodes).saveAndFlush(saved.capture());

        assertSame(podcast, saved.getValue().getPodcast());
    }

    @Test
    void missingPodcastPreventsAddTest() {
        assertThrows(ContentNotFoundException.class,
                () -> service.add(404L, new EpisodeRequest(1, "Pilot", "https://test.test/test.mp3", 60)));
        verify(episodes, never()).saveAndFlush(any(PodcastEpisode.class));
    }

    @Test
    void deleteExistingEpisodeTest() {
        Podcast podcast = new Podcast();
        podcast.setId(1L);

        PodcastEpisode episode = new PodcastEpisode();
        episode.setPodcast(podcast);

        when(episodes.findById(10L)).thenReturn(Optional.of(episode));

        service.delete(1L, 10L);

        verify(episodes).delete(episode);
    }

    @Test
    void missingEpisodeCannotBeDeletedTest() {
        assertThrows(ContentNotFoundException.class, () -> service.delete(1L, 404L));
        verify(episodes, never()).delete(any(PodcastEpisode.class));
    }

    @Test
    void movingToMissingPodcastKeepsOriginalOwnerTest() {
        Podcast source = new Podcast();
        source.setId(1L);

        PodcastEpisode episode = new PodcastEpisode();
        episode.setPodcast(source);

        when(episodes.findById(10L)).thenReturn(Optional.of(episode));

        assertThrows(ContentNotFoundException.class, () -> service.move(1L, 10L, 404L));
        assertSame(source, episode.getPodcast());

        verify(episodes, never()).flush();
    }

    @Test
    void movingWithinSamePodcastDoesNotWriteTest() {
        Podcast podcast = new Podcast();
        podcast.setId(1L);

        PodcastEpisode episode = new PodcastEpisode();
        episode.setId(10L);
        episode.setPodcast(podcast);

        when(episodes.findById(10L)).thenReturn(Optional.of(episode));

        assertEquals(10L, service.move(1L, 10L, 1L).id());

        verify(episodes, never()).flush();
    }

    @Test
    void wrongSourceIsNotFoundTrst() {
        Podcast source = new Podcast();
        source.setId(1L);

        PodcastEpisode episode = new PodcastEpisode();
        episode.setPodcast(source);

        when(episodes.findById(10L)).thenReturn(Optional.of(episode));

        assertThrows(ContentNotFoundException.class, () -> service.delete(2L, 10L));

        verify(episodes, never()).delete(episode);
    }
}

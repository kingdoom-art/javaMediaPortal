package org.example.javamediaportal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;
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


    private static final UUID SOURCE_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID TARGET_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID EPISODE_ID = UUID.fromString("00000000-0000-0000-0000-000000000010");
    private static final UUID MISSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000404");

    @Mock PodcastRepository podcasts;
    @Mock PodcastEpisodeRepository episodes;
    @InjectMocks PodcastEpisodeService service;

    @Test
    void movingChangesOwningSideWithoutDeletingEpisodeTest() {
        Podcast source = new Podcast();
        source.setId(SOURCE_ID);

        Podcast target = new Podcast();
        target.setId(TARGET_ID);

        PodcastEpisode episode = new PodcastEpisode();
        episode.setId(EPISODE_ID);
        episode.setPodcast(source);
        episode.setEpisodeNumber(3);

        when(episodes.findById(EPISODE_ID)).thenReturn(Optional.of(episode));
        when(podcasts.findById(TARGET_ID)).thenReturn(Optional.of(target));

        assertEquals(EPISODE_ID, service.move(SOURCE_ID, EPISODE_ID, TARGET_ID).id());
        assertSame(target, episode.getPodcast());

        verify(episodes).flush();
        verify(episodes, never()).delete(episode);
    }

    @Test
    void duplicateNumberDoesNotMoveEpisodeTest() {
        Podcast source = new Podcast();
        source.setId(SOURCE_ID);

        Podcast target = new Podcast();
        target.setId(TARGET_ID);

        PodcastEpisode episode = new PodcastEpisode();
        episode.setPodcast(source);
        episode.setEpisodeNumber(1);

        when(episodes.findById(EPISODE_ID)).thenReturn(Optional.of(episode));
        when(podcasts.findById(TARGET_ID)).thenReturn(Optional.of(target));
        when(episodes.existsByPodcastIdAndEpisodeNumber(TARGET_ID, 1)).thenReturn(true);

        assertThrows(DuplicateEpisodeNumberException.class, () -> service.move(SOURCE_ID, EPISODE_ID, TARGET_ID));
        assertSame(source, episode.getPodcast());
    }

    @Test
    void addPersistsEpisodeWithOwnerTest() {
        Podcast podcast = new Podcast();
        podcast.setId(SOURCE_ID);

        when(podcasts.findById(SOURCE_ID)).thenReturn(Optional.of(podcast));
        when(episodes.saveAndFlush(any(PodcastEpisode.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.add(SOURCE_ID, new EpisodeRequest(3, "Pilot", "https://test.test/test.mp3", 60));
        assertEquals(3, response.episodeNumber());
        assertEquals("Pilot", response.title());

        ArgumentCaptor<PodcastEpisode> saved = ArgumentCaptor.forClass(PodcastEpisode.class);
        verify(episodes).saveAndFlush(saved.capture());

        assertSame(podcast, saved.getValue().getPodcast());
    }

    @Test
    void missingPodcastPreventsAddTest() {
        assertThrows(ContentNotFoundException.class,
                () -> service.add(MISSING_ID, new EpisodeRequest(1, "Pilot", "https://test.test/test.mp3", 60)));
        verify(episodes, never()).saveAndFlush(any(PodcastEpisode.class));
    }

    @Test
    void deleteExistingEpisodeTest() {
        Podcast podcast = new Podcast();
        podcast.setId(SOURCE_ID);

        PodcastEpisode episode = new PodcastEpisode();
        episode.setPodcast(podcast);

        when(episodes.findById(EPISODE_ID)).thenReturn(Optional.of(episode));

        service.delete(SOURCE_ID, EPISODE_ID);

        verify(episodes).delete(episode);
    }

    @Test
    void missingEpisodeCannotBeDeletedTest() {
        assertThrows(ContentNotFoundException.class, () -> service.delete(SOURCE_ID, MISSING_ID));
        verify(episodes, never()).delete(any(PodcastEpisode.class));
    }

    @Test
    void movingToMissingPodcastKeepsOriginalOwnerTest() {
        Podcast source = new Podcast();
        source.setId(SOURCE_ID);

        PodcastEpisode episode = new PodcastEpisode();
        episode.setPodcast(source);

        when(episodes.findById(EPISODE_ID)).thenReturn(Optional.of(episode));

        assertThrows(ContentNotFoundException.class, () -> service.move(SOURCE_ID, EPISODE_ID, MISSING_ID));
        assertSame(source, episode.getPodcast());

        verify(episodes, never()).flush();
    }

    @Test
    void movingWithinSamePodcastDoesNotWriteTest() {
        Podcast podcast = new Podcast();
        podcast.setId(SOURCE_ID);

        PodcastEpisode episode = new PodcastEpisode();
        episode.setId(EPISODE_ID);
        episode.setPodcast(podcast);

        when(episodes.findById(EPISODE_ID)).thenReturn(Optional.of(episode));

        assertEquals(EPISODE_ID, service.move(SOURCE_ID, EPISODE_ID, SOURCE_ID).id());

        verify(episodes, never()).flush();
    }

    @Test
    void wrongSourceIsNotFoundTrst() {
        Podcast source = new Podcast();
        source.setId(SOURCE_ID);

        PodcastEpisode episode = new PodcastEpisode();
        episode.setPodcast(source);

        when(episodes.findById(EPISODE_ID)).thenReturn(Optional.of(episode));

        assertThrows(ContentNotFoundException.class, () -> service.delete(TARGET_ID, EPISODE_ID));

        verify(episodes, never()).delete(episode);
    }
}

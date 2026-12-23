package org.example.javamediaportal.service;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.example.javamediaportal.mongo.CommentContentType;
import org.example.javamediaportal.repository.ArticleRepository;
import org.example.javamediaportal.repository.PodcastEpisodeRepository;
import org.example.javamediaportal.repository.PodcastRepository;
import org.example.javamediaportal.repository.VideoRepository;
import org.example.javamediaportal.service.exception.ContentNotFoundException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommentContentService {
    private final ArticleRepository articleRepository;
    private final VideoRepository videoRepository;
    private final PodcastRepository podcastRepository;
    private final PodcastEpisodeRepository episodeRepository;

    //проверка наличия контернта по указанному типу
    public void checkExists(CommentContentType type, UUID id) {

        boolean exists = switch (type) {
            case ARTICLE -> articleRepository.existsById(id);
            case VIDEO -> videoRepository.existsById(id);
            case PODCAST -> podcastRepository.existsById(id);
            case EPISODE -> episodeRepository.existsById(id);
        };

        if (!exists) {
            throw new ContentNotFoundException(type.name(), id);
        }
    }
}

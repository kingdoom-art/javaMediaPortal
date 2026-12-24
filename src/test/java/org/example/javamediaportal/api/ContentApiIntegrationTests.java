package org.example.javamediaportal.api;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.example.javamediaportal.app.JavaMediaPortalApplication;
import org.example.javamediaportal.repository.ArticleRepository;
import org.example.javamediaportal.repository.PodcastRepository;
import org.example.javamediaportal.repository.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(classes = JavaMediaPortalApplication.class,
        properties = "spring.datasource.url=jdbc:h2:mem:demo_data_test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class ContentApiIntegrationTests {
    private static final UUID MISSING_ID = UUID.fromString("00000000-0000-0000-0000-000000000404");
    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper mapper;
    @Autowired
    private ArticleRepository articles;
    @Autowired
    private VideoRepository videos;
    @Autowired
    private PodcastRepository podcasts;

    @BeforeEach
    @AfterEach
    void cleanUp() {
        podcasts.deleteAll();
        videos.deleteAll();
        articles.deleteAll();
    }

    @Test
    void CRUDArticleTest() throws Exception {
        String article = """
                {"title":"First", "body":"Text", "author":"Editor", "publicationDate":"2026-12-19"}
                """;
        String location = createdPath("/api/articles", article);

        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author").value("Editor"));

        mvc.perform(get("/api/articles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(put(location)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(article.replace("First", "Updated"))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"));

        mvc.perform(post("/api/articles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(article.replace("First", ""))
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        mvc.perform(delete(location))
                .andExpect(status().isNoContent());

        mvc.perform(get(location))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void CRUDVideoTest() throws Exception {
        String video = """
                {"title":"Clip", "url":"https://test.test/video", "durationSeconds":120}
                """;
        String location = createdPath("/api/videos", video);

        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.durationSeconds").value(120));

        mvc.perform(get("/api/videos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(put(location)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(video.replace("120", "180"))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.durationSeconds").value(180));

        mvc.perform(post("/api/videos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(video.replace("https://test.test/video", "bad-url")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        mvc.perform(delete(location))
                .andExpect(status().isNoContent());

        mvc.perform(get(location))
                .andExpect(status().isNotFound());
    }

    @Test
    void replaceRemovePodcastEpisodesTest() throws Exception {
        String podcast = """
                {"title":"Show", "episodes":[{"episodeNumber":1,"title":"Pilot",
                "audioUrl":"https://test.test/test.mp3","durationSeconds":90}]}
                """;
        String location = createdPath("/api/podcasts", podcast);

        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.episodes", hasSize(1)));

        mvc.perform(get("/api/podcasts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(put(location)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(podcast.replace("Pilot", "Second")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.episodes[0].title").value("Second"));

        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.episodes", hasSize(1)))
                .andExpect(jsonPath("$.episodes[0].title").value("Second"));

        String tmp = podcast.replace("]}", ",{\"episodeNumber\":1,\"title\":\"Duplicate\",\"audioUrl\":\"https://test.test/test2.mp3\",\"durationSeconds\":30}]}");
        mvc.perform(post("/api/podcasts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tmp))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        mvc.perform(put(location).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Empty\",\"episodes\":[]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.episodes", hasSize(0)));

        mvc.perform(delete(location)).andExpect(status().isNoContent());

        mvc.perform(get(location)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void apiNotFoundErrorExceptionTest() throws Exception {
        String article = """
                {"title":"First","body":"Text","author":"Editor","publicationDate":"2026-12-19"}
                """;
        String video = """
                {"title":"Clip","url":"https://test.test/video","durationSeconds":120}
                """;
        String podcast = "{\"title\":\"Show\",\"episodes\":[]}";

        mvc.perform(put("/api/articles/" + MISSING_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(article)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));

        mvc.perform(delete("/api/articles/" + MISSING_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));

        mvc.perform(put("/api/videos/" + MISSING_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(video)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));

        mvc.perform(delete("/api/videos/" + MISSING_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));

        mvc.perform(put("/api/podcasts/" + MISSING_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(podcast)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));

        mvc.perform(delete("/api/podcasts/" + MISSING_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void apiValidationErrorExceptionTest() throws Exception {
        String tmpJson = "{\"title\":\" \" ,\"body\":\"\",\"author\":\"Editor\",\"publicationDate\":null}";
        mvc.perform(post("/api/articles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tmpJson)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details.title").exists())
                .andExpect(jsonPath("$.details.body").exists())
                .andExpect(jsonPath("$.details.publicationDate").exists());

        tmpJson = "{\"title\":\"Show\",\"episodes\":[null]}";
        mvc.perform(post("/api/podcasts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tmpJson)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void apiInvalidJsonExceptionTest() throws Exception {
        String tmpJson = "{\"title\":\"Clip\",\"durationSeconds\":\"test\"}";
        mvc.perform(post("/api/videos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tmpJson)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_JSON"));
    }

    //Генерация статьи, на основании которой будут тестироваться остальные операции
    private String createdPath(String path, String body) throws Exception {
        RequestBuilder requestBuilder = post(path)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body);

        String response = mvc.perform(requestBuilder)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isString())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return path + "/" + UUID.fromString(mapper.readTree(response).get("id").asText());
    }
}

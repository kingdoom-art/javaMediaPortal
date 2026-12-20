package org.example.javamediaportal.api;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.example.javamediaportal.app.JavaMediaPortalApplication;
import org.example.javamediaportal.repository.PodcastRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(classes = JavaMediaPortalApplication.class,
        properties = "spring.datasource.url=jdbc:h2:mem:episode_api_test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class PodcastEpisodeApiIntegrationTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired PodcastRepository podcasts;

    @AfterEach
    void cleanUp() {
        podcasts.deleteAll();
    }

    @Test
    void addMoveAndDeleteKeepEpisodeTest() throws Exception {
        long source = createPodcast("Source");
        long target = createPodcast("Target");
        String path = "/api/podcasts/" + source + "/episodes";

        String tmpJson = "{\"episodeNumber\":1,\"title\":\"Pilot\",\"audioUrl\":\"https://test.test/test.mp3\",\"durationSeconds\":60}";
        long episode = mapper.readTree(
                mvc.perform(post(path)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(tmpJson)
                        )
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.episodeNumber").value(1))
                        .andReturn()
                        .getResponse()
                        .getContentAsString()
        ).get("id").asLong();

        mvc.perform(get("/api/podcasts/" + source))
                .andExpect(jsonPath("$.episodes", hasSize(1)));

        tmpJson = "{\"targetPodcastId\":" + target + "}";
        mvc.perform(put(path + "/" + episode + "/podcast")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tmpJson)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(episode));

        mvc.perform(get("/api/podcasts/" + source))
                .andExpect(jsonPath("$.episodes", hasSize(0)));

        mvc.perform(get("/api/podcasts/" + target))
                .andExpect(jsonPath("$.episodes[0].id").value(episode));

        mvc.perform(delete("/api/podcasts/" + target + "/episodes/" + episode))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/podcasts/" + target))
                .andExpect(jsonPath("$.episodes", hasSize(0)));
    }

    @Test
    void rejectsMissingOwnershipDuplicateNumberAndInvalidRequestsTest() throws Exception {
        long source = createPodcast("Source");
        long target = createPodcast("Target");
        String sourcePath = "/api/podcasts/" + source + "/episodes";

        String episodeJson = "{\"episodeNumber\":1,\"title\":\"Pilot\",\"audioUrl\":\"https://test.test/test.mp3\",\"durationSeconds\":60}";
        long episode = mapper.readTree(
                mvc.perform(post(sourcePath)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(episodeJson)
                        )
                        .andExpect(status().isCreated())
                        .andReturn()
                        .getResponse()
                        .getContentAsString()
        ).get("id").asLong();

        mvc.perform(post(sourcePath)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(episodeJson)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        mvc.perform(post("/api/podcasts/999999/episodes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(episodeJson)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));

        mvc.perform(post(sourcePath)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(episodeJson.replace("\"durationSeconds\":60", "\"durationSeconds\":0"))
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        mvc.perform(delete("/api/podcasts/" + target + "/episodes/" + episode))
                .andExpect(status().isNotFound());

        mvc.perform(delete(sourcePath + "/999999"))
                .andExpect(status().isNotFound());

        mvc.perform(put(sourcePath + "/" + episode + "/podcast")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetPodcastId\":999999}")
                )
                .andExpect(status().isNotFound());

        mvc.perform(put(sourcePath + "/" + episode + "/podcast")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetPodcastId\":null}")
                )
                .andExpect(status().isBadRequest());

        mvc.perform(put(sourcePath + "/" + episode + "/podcast")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetPodcastId\":" + source + "}")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(episode));

        mvc.perform(post("/api/podcasts/" + target + "/episodes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(episodeJson)
                ).andExpect(status().isCreated());

        mvc.perform(put(sourcePath + "/" + episode + "/podcast")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetPodcastId\":" + target + "}")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        mvc.perform(get("/api/podcasts/" + source))
                .andExpect(jsonPath("$.episodes", hasSize(1)))
                .andExpect(jsonPath("$.episodes[0].id").value(episode));

        mvc.perform(get("/api/podcasts/" + target))
                .andExpect(jsonPath("$.episodes", hasSize(1)));
    }

    private long createPodcast(String title) throws Exception {
        JsonNode response = mapper.readTree(mvc.perform(post("/api/podcasts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + title + "\",\"episodes\":[]}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
        return response.get("id").asLong();
    }
}

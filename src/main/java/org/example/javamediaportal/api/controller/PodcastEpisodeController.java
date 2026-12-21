package org.example.javamediaportal.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.example.javamediaportal.api.dto.request.EpisodeRequest;
import org.example.javamediaportal.api.dto.request.MoveEpisodeRequest;
import org.example.javamediaportal.api.dto.responce.EpisodeResponse;
import org.example.javamediaportal.api.error.ApiError;
import org.example.javamediaportal.service.PodcastEpisodeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/podcasts/{podcastId}/episodes")
@Tag(name = "Эпизоды подкастов")
public class PodcastEpisodeController {
    private final PodcastEpisodeService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Добавить эпизод")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Эпизод создан",
                    content = @Content(schema = @Schema(implementation = EpisodeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации, дублирующийся номер или некорректный JSON",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Подкаст не найден",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public EpisodeResponse add(@PathVariable UUID podcastId, @Valid @RequestBody EpisodeRequest request) {
        return service.add(podcastId, request);
    }

    @DeleteMapping("/{episodeId}")
    @Operation(summary = "Удалить эпизод")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Эпизод удалён", content = @Content),
            @ApiResponse(responseCode = "404", description = "Подкаст или эпизод не найден",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> delete(@PathVariable UUID podcastId, @PathVariable UUID episodeId) {
        service.delete(podcastId, episodeId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{episodeId}/podcast")
    @Operation(summary = "Перенести эпизод в другой подкаст",
            description = "Номер эпизода сохраняется; при совпадении номера в целевом подкасте возвращается 400")
    @ApiResponses({
            @ApiResponse(responseCode = "400", description = "Ошибка валидации, дублирующийся номер или некорректный JSON",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Исходный или целевой подкаст либо эпизод не найден",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public EpisodeResponse move(@PathVariable UUID podcastId, @PathVariable UUID episodeId,
                                @Valid @RequestBody MoveEpisodeRequest request) {
        return service.move(podcastId, episodeId, request.targetPodcastId());
    }
}

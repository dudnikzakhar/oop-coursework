package ua.opnu.labwork2.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@Schema(description = "DTO для стандартизованої відповіді про помилку API")
public class ApiErrorResponse {

    @Schema(description = "Час виникнення помилки", example = "2026-05-30T21:19:19")
    private LocalDateTime timestamp;

    @Schema(description = "HTTP статус код помилки", example = "400")
    private Integer status;

    @Schema(description = "Назва HTTP статусу", example = "Bad Request")
    private String error;

    @Schema(description = "Детальне повідомлення про помилку", example = "Помилка валідації вхідних даних")
    private String message;

    @Schema(description = "Шлях запиту, під час якого сталася помилка", example = "/api/v1/events")
    private String path;

    @Schema(description = "Деталі помилок валідації для окремих полів (присутнє лише за наявності таких помилок)", example = "{\"title\": \"розмір має бути між 2 та 150\"}")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Map<String, String> validationErrors;
}
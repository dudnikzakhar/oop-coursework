package ua.opnu.labwork2.event.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "DTO для відповіді з інформацією про подію")
public class EventResponse {

    @Schema(description = "Унікальний ідентифікатор події", example = "1")
    private Long id;

    @Schema(description = "Назва події", example = "Deadlock Summer Championship")
    private String title;

    @Schema(description = "Детальний опис події", example = "Масштабний кіберспортивний турнір серед студентських команд. Формат проведення: 6v6.")
    private String description;

    @Schema(description = "Дата проведення події", example = "2026-07-17")
    private LocalDate date;

    @Schema(description = "Дата проведення події. Не може бути в минулому.", example = "2026-07-17")
    private String location;

    @Schema(description = "Унікальний ідентифікатор організатора події", example = "1")
    private Long organizerId;
}
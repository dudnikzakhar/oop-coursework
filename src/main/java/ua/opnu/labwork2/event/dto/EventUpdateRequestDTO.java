package ua.opnu.labwork2.event.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "DTO для оновлення даних існуючої події")
public class EventUpdateRequestDTO {

    @Schema(description = "Назва події", example = "Deadlock Summer Championship")
    @Size(min = 2, max = 150)
    @NotBlank
    private String title;

    @Schema(description = "Детальний опис події", example = "Масштабний кіберспортивний турнір серед студентських команд. Формат проведення: 6v6.")
    @Size(min = 10, max = 2000)
    @NotBlank
    private String description;

    @Schema(description = "Дата проведення події. Не може бути в минулому.", example = "2026-07-17")
    @FutureOrPresent
    @NotNull
    private LocalDate date;

    @Schema(description = "Місце проведення події (фізична адреса або онлайн-платформа)", example = "Одеса, просп. Шевченка, 1/4")
    @Size(min = 5, max = 200)
    @NotBlank
    private String location;

    @Schema(description = "Унікальний ідентифікатор організатора події", example = "1")
    @NotNull(message = "Organizer ID is required")
    private Long organizerId;
}
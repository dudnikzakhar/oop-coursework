package ua.opnu.labwork2.registration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;
import ua.opnu.labwork2.registration.Status;

import java.time.LocalDate;

@Data
@Schema(description = "DTO для оновлення існуючої реєстрації")
public class RegistrationUpdateRequestDTO {

    @Schema(description = "Нова дата реєстрації. Не може бути в майбутньому.", example = "2026-05-20")
    @PastOrPresent
    @NotNull
    private LocalDate registrationDate;

    @Schema(description = "Новий статус реєстрації", example = "APPROVED")
    @NotNull
    private Status status;
}
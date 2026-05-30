package ua.opnu.labwork2.registration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;
import ua.opnu.labwork2.registration.Status;

import java.time.LocalDate;

@Data
@Schema(description = "DTO для створення нової реєстрації учасника на подію")
public class RegistrationCreateRequestDTO {

    @Schema(description = "Дата створення реєстрації. Не може бути в майбутньому.", example = "2026-05-18")
    @PastOrPresent
    @NotNull
    private LocalDate registrationDate;

    @Schema(description = "Поточний статус реєстрації", example = "PENDING")
    @NotNull
    private Status status;

    @Schema(description = "Унікальний ідентифікатор учасника", example = "1")
    @NotNull
    private Long participantId;

    @Schema(description = "Унікальний ідентифікатор події", example = "1")
    @NotNull
    private Long eventId;
}
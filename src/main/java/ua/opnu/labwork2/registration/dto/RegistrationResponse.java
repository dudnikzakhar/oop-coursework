package ua.opnu.labwork2.registration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import ua.opnu.labwork2.registration.Status;

import java.time.LocalDate;

@Data
@Schema(description = "DTO для відповіді з інформацією про реєстрацію")
public class RegistrationResponse {

    @Schema(description = "Унікальний ідентифікатор реєстрації", example = "1")
    private Long id;

    @Schema(description = "Дата створення реєстрації", example = "2026-05-18")
    private LocalDate registrationDate;

    @Schema(description = "Поточний статус реєстрації", example = "APPROVED")
    private Status status;
}
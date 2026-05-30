package ua.opnu.labwork2.registration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ua.opnu.labwork2.registration.Status;

@Data
@Schema(description = "DTO для оновлення статусу існуючої реєстрації")
public class RegistrationStatusUpdateRequestDTO {

    @NotNull
    @Schema(description = "Новий статус, який потрібно встановити для реєстрації", example = "APPROVED")
    private Status status;
}
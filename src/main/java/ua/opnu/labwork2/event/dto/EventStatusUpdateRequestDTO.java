package ua.opnu.labwork2.event.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ua.opnu.labwork2.registration.Status;

@Data
@Schema(description = "DTO для оновлення статусу події")
public class EventStatusUpdateRequestDTO {

    @Schema(description = "Новий статус події", example = "APPROVED")
    @NotNull
    private Status status;
}
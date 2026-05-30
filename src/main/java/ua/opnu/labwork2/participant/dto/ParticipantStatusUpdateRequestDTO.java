package ua.opnu.labwork2.participant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "DTO для оновлення статусу учасника")
public class ParticipantStatusUpdateRequestDTO {

    @Schema(description = "Новий статус учасника", example = "ACTIVE")
    @NotBlank
    private String status;
}
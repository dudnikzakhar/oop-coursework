package ua.opnu.labwork2.organizer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "DTO для оновлення статусу організатора")
public class OrganizerStatusUpdateRequestDTO {

    @Schema(description = "Новий статус організатора", example = "ACTIVE")
    @NotBlank
    private String status;
}
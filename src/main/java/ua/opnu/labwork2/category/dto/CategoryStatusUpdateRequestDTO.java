package ua.opnu.labwork2.category.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "DTO для оновлення статусу категорії")
public class CategoryStatusUpdateRequestDTO {

    @Schema(description = "Новий статус категорії", example = "ACTIVE")
    @NotBlank
    private String status;
}
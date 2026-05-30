package ua.opnu.labwork2.category.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "DTO для оновлення існуючої категорії")
public class CategoryUpdateRequestDTO {

    @Schema(description = "Назва категорії", example = "Кіберспорт")
    @NotBlank
    @Size(min = 2, max = 150)
    private String name;

    @Schema(description = "Детальний опис категорії", example = "Турніри, змагання та заходи.")
    @NotBlank
    @Size(min = 10, max = 2000)
    private String description;
}
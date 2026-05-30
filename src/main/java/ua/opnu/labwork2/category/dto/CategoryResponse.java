package ua.opnu.labwork2.category.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "DTO для відповіді з інформацією про категорію")
public class CategoryResponse {

    @Schema(description = "Унікальний ідентифікатор категорії", example = "1")
    private Long id;

    @Schema(description = "Назва категорії", example = "Кіберспорт")
    private String name;

    @Schema(description = "Детальний опис категорії", example = "Турніри, змагання та заходи.")
    private String description;
}
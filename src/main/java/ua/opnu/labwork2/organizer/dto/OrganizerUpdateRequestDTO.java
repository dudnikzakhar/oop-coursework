package ua.opnu.labwork2.organizer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "DTO для оновлення даних існуючого організатора")
public class OrganizerUpdateRequestDTO {

    @Schema(description = "Ім'я організатора", example = "Олег")
    @NotBlank
    @Size(min = 2, max = 50)
    private String firstName;

    @Schema(description = "Прізвище організатора", example = "Коваль")
    @NotBlank
    @Size(min = 2, max = 50)
    private String lastName;

    @Schema(description = "Електронна пошта організатора", example = "oleg@mail.com")
    @NotBlank
    @Email
    @Size(max = 100)
    private String email;

    @Schema(description = "Назва організації", example = "Natus Vincere")
    @NotBlank
    @Size(min = 2, max = 150)
    private String organization;
}
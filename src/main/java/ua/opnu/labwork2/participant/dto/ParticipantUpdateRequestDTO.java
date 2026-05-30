package ua.opnu.labwork2.participant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "DTO для оновлення даних існуючого учасника")
public class ParticipantUpdateRequestDTO {

    @Schema(description = "Ім'я учасника", example = "Захар")
    @NotBlank
    @Size(min = 2, max = 50)
    private String firstName;

    @Schema(description = "Прізвище учасника", example = "Прохоров")
    @NotBlank
    @Size(min = 2, max = 50)
    private String lastName;

    @Schema(description = "Електронна пошта учасника", example = "zakhar@mail.com")
    @NotBlank
    @Email
    @Size(max = 100)
    private String email;

    @Schema(description = "Контактний номер телефону (допускаються цифри, пробіли та знак '+')", example = "+380 50 123 4567")
    @NotBlank
    @Size(min = 10, max = 20)
    @Pattern(regexp = "^[0-9\\s+]+$", message = "Phone number can only contain digits, spaces and '+' symbol")
    private String phone;
}

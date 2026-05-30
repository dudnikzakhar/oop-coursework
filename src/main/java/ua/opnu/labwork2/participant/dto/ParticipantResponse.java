package ua.opnu.labwork2.participant.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "DTO для відповіді з інформацією про учасника")
public class ParticipantResponse {

    @Schema(description = "Унікальний ідентифікатор учасника", example = "1")
    private Long id;

    @Schema(description = "Ім'я учасника", example = "Захар")
    private String firstName;

    @Schema(description = "Прізвище учасника", example = "Прохоров")
    private String lastName;

    @Schema(description = "Електронна пошта учасника", example = "zakhar@mail.com")
    private String email;

    @Schema(description = "Контактний номер телефону", example = "+380 50 123 4567")
    private String phone;
}

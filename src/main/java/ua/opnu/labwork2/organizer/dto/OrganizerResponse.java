package ua.opnu.labwork2.organizer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "DTO для відповіді з інформацією про організатора")
public class OrganizerResponse {

    @Schema(description = "Унікальний ідентифікатор організатора", example = "1")
    private Long id;

    @Schema(description = "Ім'я організатора", example = "Олег")
    private String firstName;

    @Schema(description = "Прізвище організатора", example = "Коваль")
    private String lastName;

    @Schema(description = "Електронна пошта організатора", example = "oleg@mail.com")
    private String email;

    @Schema(description = "Назва організації", example = "Natus Vincere")
    private String organization;
}
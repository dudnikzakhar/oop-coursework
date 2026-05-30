package ua.opnu.labwork2.registration.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.opnu.labwork2.dto.ApiErrorResponse;
import ua.opnu.labwork2.exception.BadRequestException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.registration.dto.RegistrationCreateRequestDTO;
import ua.opnu.labwork2.registration.dto.RegistrationResponse;
import ua.opnu.labwork2.registration.dto.RegistrationStatusUpdateRequestDTO;
import ua.opnu.labwork2.registration.service.RegistrationService;

import java.util.List;

@RestController
@RequestMapping(RegistrationController.BASE_PATH)
@Tag(name = "Управління реєстраціями", description = "Операції для роботи з реєстраціями (створення, пошук, оновлення статусу та видалення)")
public class RegistrationController {
    public static final String BASE_PATH = "/registrations";

    private final RegistrationService service;

    @Autowired
    public RegistrationController(RegistrationService service) {
        this.service = service;
    }

    @Operation(
            summary = "Створення нової реєстрації",
            description = "Реєструє учасника на подію та зберігає запис у базі даних.",
            operationId = "addRegistration",
            tags = {"Registration", "Create"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Реєстрацію успішно створено.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RegistrationResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Помилка валідації або відсутні дані в запиті.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Конфлікт (учасник вже зареєстрований на цю подію).",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @PostMapping()
    public ResponseEntity<RegistrationResponse> addRegistration(
            @Parameter(description = "Дані для створення нової реєстрації", required = true)
            @RequestBody @Valid RegistrationCreateRequestDTO registrationDTO) {
        if (registrationDTO == null) {
            throw new BadRequestException("Registration data is missing");
        }

        RegistrationResponse r = service.addRegistration(registrationDTO);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .header("Location", BASE_PATH + "/" + r.getId())
                .body(r);
    }

    @Operation(
            summary = "Отримання списку всіх реєстрацій",
            description = "Повертає масив усіх існуючих реєстрацій. Якщо список порожній, повертає статус 204 No Content.",
            operationId = "getRegistrations",
            tags = {"Registration", "Find All"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список реєстрацій успішно отримано.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RegistrationResponse.class))
            ),
            @ApiResponse(
                    responseCode = "204",
                    description = "Реєстрації відсутні.",
                    content = @Content
            ),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @GetMapping()
    public ResponseEntity<List<RegistrationResponse>> getRegistrations() {
        List<RegistrationResponse> list = service.getAllRegistrations();
        if (list.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(list);
    }

    @Operation(
            summary = "Отримання даних реєстрації за ідентифікатором",
            description = "Виконує пошук реєстрації в базі даних за її унікальним ID.",
            operationId = "getRegistrationById",
            tags = {"Registration", "Find by Id"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Реєстрацію успішно знайдено.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RegistrationResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некоректний формат ID.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFoundResponse"),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @GetMapping("/{id}")
    public ResponseEntity<RegistrationResponse> getRegistrationById(
            @Parameter(description = "Унікальний ідентифікатор реєстрації", required = true, example = "1")
            @PathVariable Long id) {
        if (id < 0) {
            throw new BadRequestException("Registration id is negative");
        }
        RegistrationResponse registration = service.getRegistrationById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found with id: " + id));
        return ResponseEntity.status(HttpStatus.OK).body(registration);
    }

    @Operation(
            summary = "Оновлення статусу реєстрації",
            description = "Змінює статус існуючої реєстрації (наприклад, з PENDING на APPROVED) за її ID.",
            operationId = "updateRegistrationStatus",
            tags = {"Registration", "Update"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Статус реєстрації успішно оновлено.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RegistrationResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некоректний формат ID або помилка валідації статусу.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFoundResponse"),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @PutMapping("/{id}/status")
    public ResponseEntity<RegistrationResponse> updateRegistrationStatus(
            @Parameter(description = "Унікальний ідентифікатор реєстрації", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Новий статус реєстрації", required = true)
            @RequestBody @Valid RegistrationStatusUpdateRequestDTO registrationDTO) {
        if (id < 0) {
            throw new BadRequestException("Registration id is negative");
        }

        RegistrationResponse updatedRegistration = service.updateRegistrationStatus(registrationDTO, id);
        return ResponseEntity.status(HttpStatus.OK).body(updatedRegistration);
    }

    @Operation(
            summary = "Видалення реєстрації за ідентифікатором",
            description = "Видаляє запис про реєстрацію з бази даних.",
            operationId = "deleteRegistration",
            tags = {"Registration", "Delete"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Реєстрацію успішно видалено.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RegistrationResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некоректний формат ID.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFoundResponse"),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<RegistrationResponse> deleteRegistration(
            @Parameter(description = "Унікальний ідентифікатор реєстрації для видалення", required = true, example = "1")
            @PathVariable Long id) {
        if (id < 0) {
            throw new BadRequestException("Registration id is negative");
        }

        RegistrationResponse deletedRegistration = service.deleteRegistration(id);
        return ResponseEntity.status(HttpStatus.OK).body(deletedRegistration);
    }
}
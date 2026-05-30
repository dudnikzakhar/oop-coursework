package ua.opnu.labwork2.participant.controller;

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
import ua.opnu.labwork2.event.dto.EventResponse;
import ua.opnu.labwork2.exception.BadRequestException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.participant.dto.ParticipantCreateRequestDTO;
import ua.opnu.labwork2.participant.dto.ParticipantResponse;
import ua.opnu.labwork2.participant.dto.ParticipantUpdateRequestDTO;
import ua.opnu.labwork2.participant.service.ParticipantService;

import java.util.List;

@RestController
@RequestMapping(ParticipantController.BASE_PATH)
@Tag(name = "Управління учасниками", description = "Операції для роботи з учасниками (реєстрація нових, пошук, оновлення, видалення та перегляд подій учасника)")
public class ParticipantController {
    public static final String BASE_PATH = "/participants";

    private final ParticipantService service;

    @Autowired
    public ParticipantController(ParticipantService service) {
        this.service = service;
    }

    @Operation(
            summary = "Створення нового учасника",
            description = "Зберігає нового учасника в базі даних на основі переданих параметрів DTO.",
            operationId = "addParticipant",
            tags = {"Participant", "Create"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Учасника успішно створено.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ParticipantResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Помилка валідації або відсутні дані в запиті.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @PostMapping()
    public ResponseEntity<ParticipantResponse> addParticipant(
            @Parameter(description = "Дані для реєстрації нового учасника", required = true)
            @RequestBody @Valid ParticipantCreateRequestDTO participantDTO) {
        if (participantDTO == null) {
            throw new BadRequestException("Participant data is missing");
        }

        ParticipantResponse p = service.addParticipant(participantDTO);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .header("Location", BASE_PATH + "/" + p.getId())
                .body(p);
    }

    @Operation(
            summary = "Отримання списку всіх учасників",
            description = "Повертає масив усіх зареєстрованих учасників. Якщо список порожній, повертає статус 204 No Content.",
            operationId = "getParticipants",
            tags = {"Participant", "Find All"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список учасників успішно отримано.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ParticipantResponse.class))
            ),
            @ApiResponse(
                    responseCode = "204",
                    description = "Учасники відсутні (база даних порожня).",
                    content = @Content
            ),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @GetMapping()
    public ResponseEntity<List<ParticipantResponse>> getParticipants() {
        List<ParticipantResponse> list = service.getAllParticipants();
        if (list.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.status(HttpStatus.OK).body(list);
    }

    @Operation(
            summary = "Отримання даних учасника за ідентифікатором",
            description = "Виконує пошук учасника в базі даних за його унікальним ID.",
            operationId = "getParticipantById",
            tags = {"Participant", "Find by Id"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Учасника успішно знайдено.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ParticipantResponse.class))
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
    public ResponseEntity<ParticipantResponse> getParticipantById(
            @Parameter(description = "Унікальний ідентифікатор учасника", required = true, example = "1")
            @PathVariable Long id) {
        if (id < 0) {
            throw new BadRequestException("Participant id is negative");
        }

        ParticipantResponse participant = service.getParticipantById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Participant not found with id: " + id));
        return ResponseEntity.status(HttpStatus.OK).body(participant);
    }

    @Operation(
            summary = "Оновлення даних існуючого учасника",
            description = "Повністю замінює дані існуючого учасника за його унікальним ID.",
            operationId = "updateParticipant",
            tags = {"Participant", "Update"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Дані учасника успішно оновлено.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ParticipantResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некоректний формат ID або помилка валідації.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFoundResponse"),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ParticipantResponse> updateParticipant(
            @Parameter(description = "Унікальний ідентифікатор учасника для оновлення", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Нові дані учасника", required = true)
            @RequestBody @Valid ParticipantUpdateRequestDTO participantDTO) {
        if (id < 0) {
            throw new BadRequestException("Participant id is negative");
        }
        if (participantDTO == null) {
            throw new BadRequestException("Participant data is missing");
        }

        ParticipantResponse updatedParticipant = service.updateParticipant(participantDTO, id);
        return ResponseEntity.status(HttpStatus.OK).body(updatedParticipant);
    }

    @Operation(
            summary = "Видалення учасника за ідентифікатором",
            description = "Видаляє учасника з бази даних. Повертає об'єкт видаленого учасника.",
            operationId = "deleteParticipant",
            tags = {"Participant", "Delete"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Учасника успішно видалено.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ParticipantResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некоректний формат ID.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Конфлікт (наприклад, учасник має активні реєстрації на події).",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFoundResponse"),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ParticipantResponse> deleteParticipant(
            @Parameter(description = "Унікальний ідентифікатор учасника для видалення", required = true, example = "1")
            @PathVariable Long id) {
        if (id < 0) {
            throw new BadRequestException("Participant id is negative");
        }

        ParticipantResponse deletedParticipant = service.deleteParticipant(id);

        return ResponseEntity.status(HttpStatus.OK).body(deletedParticipant);
    }

    @Operation(
            summary = "Отримання списку подій, на які зареєстрований учасник",
            description = "Повертає всі події, до яких долучився вказаний учасник.",
            operationId = "getParticipantEvents",
            tags = {"Participant", "Events"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список подій успішно отримано.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = EventResponse.class))
            ),
            @ApiResponse(
                    responseCode = "204",
                    description = "Учасник не зареєстрований на жодну подію.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некоректний формат ID учасника.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFoundResponse"),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @GetMapping("/{id}/events")
    public ResponseEntity<List<EventResponse>> getParticipantEvents(
            @Parameter(description = "Унікальний ідентифікатор учасника", required = true, example = "1")
            @PathVariable Long id) {
        if (id < 0) {
            throw new BadRequestException("Participant id is negative");
        }

        List<EventResponse> list = service.getEventsByParticipantId(id);

        if (list.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.status(HttpStatus.OK).body(list);
    }
}
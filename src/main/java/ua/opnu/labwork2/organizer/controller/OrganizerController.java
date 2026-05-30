package ua.opnu.labwork2.organizer.controller;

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
import ua.opnu.labwork2.organizer.dto.OrganizerCreateRequestDTO;
import ua.opnu.labwork2.organizer.dto.OrganizerResponse;
import ua.opnu.labwork2.organizer.dto.OrganizerUpdateRequestDTO;
import ua.opnu.labwork2.organizer.service.OrganizerService;

import java.util.List;

@RestController
@RequestMapping(OrganizerController.BASE_PATH)
@Tag(name = "Управління організаторами", description = "Операції для роботи з організаторами (створення, пошук, оновлення, видалення та перегляд подій організатора)")
public class OrganizerController {
    public static final String BASE_PATH = "/organizers";

    private final OrganizerService service;

    @Autowired
    public OrganizerController(OrganizerService service) {
        this.service = service;
    }

    @Operation(
            summary = "Створення нового організатора",
            description = "Зберігає нового організатора в базі даних на основі переданих параметрів DTO.",
            operationId = "addOrg",
            tags = {"Organizer", "Create"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Організатора успішно створено.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = OrganizerResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Помилка валідації або відсутні дані в запиті.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @PostMapping()
    public ResponseEntity<OrganizerResponse> addOrg(
            @Parameter(description = "Дані для створення нового організатора", required = true)
            @RequestBody @Valid OrganizerCreateRequestDTO organizerDTO) {
        if (organizerDTO == null) {
            throw new BadRequestException("Organizer data is missing");
        }

        OrganizerResponse org = service.addOrganizer(organizerDTO);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .header("Location", BASE_PATH + "/" + org.getId())
                .body(org);
    }

    @Operation(
            summary = "Отримання списку всіх організаторів",
            description = "Повертає масив усіх зареєстрованих організаторів. Якщо список порожній, повертає статус 204 No Content.",
            operationId = "getOrg",
            tags = {"Organizer", "Find All"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список організаторів успішно отримано.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = OrganizerResponse.class))
            ),
            @ApiResponse(
                    responseCode = "204",
                    description = "Організатори відсутні.",
                    content = @Content
            ),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @GetMapping()
    public ResponseEntity<List<OrganizerResponse>> getOrg() {
        List<OrganizerResponse> list = service.getAllOrganizers();

        if (list.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(list);
    }

    @Operation(
            summary = "Отримання даних організатора за ідентифікатором",
            description = "Виконує пошук організатора в базі даних за його унікальним ID.",
            operationId = "getOrgById",
            tags = {"Organizer", "Find by Id"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Організатора успішно знайдено.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = OrganizerResponse.class))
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
    public ResponseEntity<OrganizerResponse> getOrgById(
            @Parameter(description = "Унікальний ідентифікатор організатора", required = true, example = "1")
            @PathVariable Long id) {
        if (id < 0) {
            throw new BadRequestException("Organizer id is negative");
        }

        OrganizerResponse organizer = service.getOrganizerById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organizer not found with id: " + id));
        return ResponseEntity.status(HttpStatus.OK).body(organizer);
    }

    @Operation(
            summary = "Оновлення даних існуючого організатора",
            description = "Повністю замінює дані існуючого організатора за його унікальним ID.",
            operationId = "updateOrg",
            tags = {"Organizer", "Update"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Дані організатора успішно оновлено.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = OrganizerResponse.class))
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
    public ResponseEntity<OrganizerResponse> updateOrg(
            @Parameter(description = "Унікальний ідентифікатор організатора для оновлення", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Нові дані організатора", required = true)
            @RequestBody @Valid OrganizerUpdateRequestDTO organizerDTO) {
        if (id < 0) {
            throw new BadRequestException("Organizer id is negative");
        }

        if (organizerDTO == null) {
            throw new BadRequestException("Organizer data is missing");
        }

        OrganizerResponse newOrg = service.updateOrganization(organizerDTO, id);

        return ResponseEntity.status(HttpStatus.OK).body(newOrg);
    }

    @Operation(
            summary = "Видалення організатора за ідентифікатором",
            description = "Видаляє організатора з бази даних. Повертає об'єкт видаленого організатора.",
            operationId = "deleteOrg",
            tags = {"Organizer", "Delete"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Організатора успішно видалено.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = OrganizerResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некоректний формат ID.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Конфлікт (наприклад, організатор має прив'язані події).",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFoundResponse"),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<OrganizerResponse> deleteOrg(
            @Parameter(description = "Унікальний ідентифікатор організатора для видалення", required = true, example = "1")
            @PathVariable Long id) {
        if (id < 0) {
            throw new BadRequestException("Organizer id is negative");
        }

        OrganizerResponse deletedOrg = service.deleteOrganizer(id);

        return ResponseEntity.status(HttpStatus.OK).body(deletedOrg);
    }

    @Operation(
            summary = "Отримання списку подій організатора",
            description = "Повертає всі події, які були створені або прив'язані до вказаного організатора.",
            operationId = "getEventsByOrgId",
            tags = {"Organizer", "Events"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список подій успішно отримано.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = EventResponse.class))
            ),
            @ApiResponse(
                    responseCode = "204",
                    description = "У цього організатора немає створених подій.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некоректний формат ID організатора.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFoundResponse"),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @GetMapping("/{id}/events")
    public ResponseEntity<List<EventResponse>> getEventsByOrgId(
            @Parameter(description = "Унікальний ідентифікатор організатора", required = true, example = "1")
            @PathVariable Long id) {
        if (id < 0) {
            throw new BadRequestException("Organizer id is negative");
        }

        List<EventResponse> list = service.getEventsByOrgId(id);

        if (list.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.status(HttpStatus.OK).body(list);
    }
}
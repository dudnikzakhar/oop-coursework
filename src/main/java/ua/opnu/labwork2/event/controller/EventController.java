package ua.opnu.labwork2.event.controller;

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
import ua.opnu.labwork2.event.dto.EventCreateRequestDTO;
import ua.opnu.labwork2.event.dto.EventResponse;
import ua.opnu.labwork2.event.dto.EventUpdateRequestDTO;
import ua.opnu.labwork2.event.service.EventService;
import ua.opnu.labwork2.exception.BadRequestException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.participant.dto.ParticipantResponse;
import ua.opnu.labwork2.registration.dto.RegistrationResponse;

import java.util.List;

@RestController
@RequestMapping(EventController.BASE_PATH)
@Tag(name = "Управління подіями", description = "Операції для роботи з подіями (створення, пошук, оновлення, прив'язка категорій та учасників)")
public class EventController {
    public static final String BASE_PATH = "/events";

    private final EventService service;

    @Autowired
    public EventController(EventService service) {
        this.service = service;
    }

    @Operation(
            summary = "Створення нових подій",
            description = "Створює та зберігає нову подію в базі даних на основі переданих параметрів DTO.",
            operationId = "addEvent",
            tags = {"Event", "Create"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Подію успішно створено.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = EventResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Помилка валідації або відсутні дані в запиті.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @PostMapping()
    public ResponseEntity<EventResponse> addEvent(
            @Parameter(description = "Дані для створення нової події", required = true)
            @RequestBody @Valid EventCreateRequestDTO eventDTO) {
        if (eventDTO == null) {
            throw new BadRequestException("Event data is missing");
        }
        EventResponse e = service.addEvent(eventDTO);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .header("Location", BASE_PATH + "/" + e.getId())
                .body(e);
    }

    @Operation(
            summary = "Отримання списку всіх подій",
            description = "Повертає масив усіх доступних подій. Якщо список порожній, повертає статус 204 No Content.",
            operationId = "getAllEvents",
            tags = {"Event", "Find All"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список подій успішно отримано.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = EventResponse.class))
            ),
            @ApiResponse(
                    responseCode = "204",
                    description = "Події відсутні.",
                    content = @Content
            ),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @GetMapping()
    public ResponseEntity<List<EventResponse>> getEvents() {
        List<EventResponse> list = service.getAllEvents();

        if (list.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.status(HttpStatus.OK).body(list);
    }

    @Operation(
            summary = "Отримання даних події за ідентифікатором",
            description = "Виконує пошук події в базі даних за її унікальним ID.",
            operationId = "findEventById",
            tags = {"Event", "Find by Id"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Подію успішно знайдено.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = EventResponse.class))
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
    public ResponseEntity<EventResponse> getEventById(
            @Parameter(description = "Унікальний ідентифікатор події", required = true, example = "1")
            @PathVariable Long id) {
        if (id < 0) {
            throw new BadRequestException("Event id is negative");
        }

        EventResponse event = service.getEventById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));

        return ResponseEntity.ok(event);
    }

    @Operation(
            summary = "Оновлення даних існуючої події",
            description = "Повністю замінює дані існуючої події за її унікальним ID.",
            operationId = "updateEvent",
            tags = {"Event", "Update"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Подію успішно оновлено.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = EventResponse.class))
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
    public ResponseEntity<EventResponse> updateEvent(
            @Parameter(description = "Унікальний ідентифікатор події для оновлення", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Нові дані події", required = true)
            @RequestBody @Valid EventUpdateRequestDTO eventDTO) {
        if (id < 0) {
            throw new BadRequestException("Event id is negative");
        }
        if (eventDTO == null) {
            throw new BadRequestException("Event data is missing");
        }

        EventResponse updatedEvent = service.updateEvent(eventDTO, id);

        return ResponseEntity.status(HttpStatus.OK).body(updatedEvent);
    }

    @Operation(
            summary = "Видалення події за ідентифікатором",
            description = "Видаляє подію з бази даних. Повертає об'єкт видаленої події.",
            operationId = "deleteEvent",
            tags = {"Event", "Delete"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Подію успішно видалено.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = EventResponse.class))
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
    public ResponseEntity<EventResponse> deleteEvent(
            @Parameter(description = "Унікальний ідентифікатор події для видалення", required = true, example = "1")
            @PathVariable Long id) {
        if (id < 0) {
            throw new BadRequestException("Event id is negative");
        }

        EventResponse deletedEvent = service.deleteEvent(id);

        return ResponseEntity.status(HttpStatus.OK).body(deletedEvent);
    }

    @Operation(
            summary = "Отримання подій за ідентифікатором категорії",
            description = "Повертає список подій, які належать до вказаної категорії.",
            operationId = "getEventsByCategory",
            tags = {"Event", "Filter"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список подій успішно отримано.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = EventResponse.class))
            ),
            @ApiResponse(
                    responseCode = "204",
                    description = "Події у цій категорії відсутні.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некоректний формат ID категорії.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFoundResponse"),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<EventResponse>> getEventsByCategory(
            @Parameter(description = "Ідентифікатор категорії", required = true, example = "1")
            @PathVariable Long categoryId) {
        if (categoryId < 0) {
            throw new BadRequestException("Category id is negative");
        }

        List<EventResponse> list = service.getEventsByCategoryId(categoryId);

        if (list.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(list);
    }

    @Operation(
            summary = "Отримання списку учасників події",
            description = "Повертає список усіх учасників, зареєстрованих на конкретну подію.",
            operationId = "getEventParticipants",
            tags = {"Event", "Participants"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список учасників успішно отримано.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ParticipantResponse.class))
            ),
            @ApiResponse(
                    responseCode = "204",
                    description = "На подію ще ніхто не зареєструвався.",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некоректний формат ID події.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFoundResponse"),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @GetMapping("/{id}/participants")
    public ResponseEntity<List<ParticipantResponse>> getEventParticipants(
            @Parameter(description = "Ідентифікатор події", required = true, example = "1")
            @PathVariable Long id) {
        if (id < 0) {
            throw new BadRequestException("Event id is negative");
        }

        List<ParticipantResponse> list = service.getParticipantsByEventId(id);
        if (list.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(list);
    }

    @Operation(
            summary = "Отримання списку реєстрацій на подію",
            description = "Повертає всі об'єкти реєстрацій (із їх статусами), що стосуються вказаної події.",
            operationId = "getEventRegistrations",
            tags = {"Event", "Registrations"}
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
            @ApiResponse(
                    responseCode = "400",
                    description = "Некоректний формат ID події.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFoundResponse"),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @GetMapping("/{id}/registrations")
    public ResponseEntity<List<RegistrationResponse>> getEventRegistrations(
            @Parameter(description = "Ідентифікатор події", required = true, example = "1")
            @PathVariable Long id) {
        if (id < 0) {
            throw new BadRequestException("Event id is negative");
        }

        List<RegistrationResponse> list = service.getRegistrationsByEventId(id);

        if (list.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(list);
    }

    @Operation(
            summary = "Додавання категорії до події",
            description = "Встановлює зв'язок Many-To-Many між вказаною подією та категорією.",
            operationId = "addCategoryToEvent",
            tags = {"Event", "Categories Management"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Категорію успішно додано до події.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = EventResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некоректний формат ID події або категорії.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFoundResponse"),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @PostMapping("/{id}/categories/{categoryId}")
    public ResponseEntity<EventResponse> addCategoryToEvent(
            @Parameter(description = "Ідентифікатор події", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Ідентифікатор категорії", required = true, example = "2")
            @PathVariable Long categoryId) {
        if (id < 0 || categoryId < 0) {
            throw new BadRequestException("ID cannot be negative");
        }

        EventResponse updatedEvent = service.addCategoryToEvent(id, categoryId);
        return ResponseEntity.status(HttpStatus.OK).body(updatedEvent);
    }

    @Operation(
            summary = "Видалення категорії з події",
            description = "Розриває зв'язок Many-To-Many між вказаною подією та категорією.",
            operationId = "removeCategoryFromEvent",
            tags = {"Event", "Categories Management"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Категорію успішно видалено з події.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = EventResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некоректний формат ID події або категорії.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFoundResponse"),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @DeleteMapping("/{id}/categories/{categoryId}")
    public ResponseEntity<EventResponse> removeCategoryFromEvent(
            @Parameter(description = "Ідентифікатор події", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Ідентифікатор категорії", required = true, example = "2")
            @PathVariable Long categoryId) {
        if (id < 0 || categoryId < 0) {
            throw new BadRequestException("ID cannot be negative");
        }

        EventResponse updatedEvent = service.removeCategoryFromEvent(id, categoryId);
        return ResponseEntity.status(HttpStatus.OK).body(updatedEvent);
    }
}
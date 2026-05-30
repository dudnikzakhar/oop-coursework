package ua.opnu.labwork2.category.controller;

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
import ua.opnu.labwork2.category.dto.CategoryCreateRequestDTO;
import ua.opnu.labwork2.category.dto.CategoryResponse;
import ua.opnu.labwork2.category.dto.CategoryUpdateRequestDTO;
import ua.opnu.labwork2.category.service.CategoryService;
import ua.opnu.labwork2.dto.ApiErrorResponse;
import ua.opnu.labwork2.exception.BadRequestException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;

import java.util.List;

@RestController
@RequestMapping(CategoryController.BASE_PATH)
@Tag(name = "Управління категоріями", description = "Операції для роботи з категоріями (пошук, створення, оновлення та видалення)")
public class CategoryController {

    public static final String BASE_PATH = "/categories";

    private final CategoryService service;

    @Autowired
    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @Operation(
            summary = "Створення нової категорії",
            description = "Зберігає нову категорію в базі даних на основі переданих параметрів DTO.",
            operationId = "addCategory",
            tags = {"Category", "Create"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Категорію успішно створено.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CategoryResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Помилка валідації або відсутні дані в запиті.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @PostMapping()
    public ResponseEntity<CategoryResponse> addCategory(
            @Parameter(description = "Дані для створення нової категорії", required = true)
            @RequestBody @Valid CategoryCreateRequestDTO categoryDTO) {
        if (categoryDTO == null) {
            throw new BadRequestException("Category data is missing");
        }
        CategoryResponse savedCategory = service.addCategory(categoryDTO);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .header("Location", BASE_PATH + "/" + savedCategory.getId())
                .body(savedCategory);
    }

    @Operation(
            summary = "Отримання списку всіх категорій",
            description = "Повертає масив усіх доступних категорій. Якщо список порожній, повертає статус 204 No Content.",
            operationId = "getAllCategories",
            tags = {"Category", "Find All"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Список категорій успішно отримано.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CategoryResponse.class))
            ),
            @ApiResponse(
                    responseCode = "204",
                    description = "Категорії відсутні (база даних порожня).",
                    content = @Content
            ),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @GetMapping()
    public ResponseEntity<List<CategoryResponse>> getCategories() {
        List<CategoryResponse> list = service.getAllCategories();
        if (list.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(list);
    }

    @Operation(
            summary = "Отримання даних категорії за ідентифікатором",
            description = "Виконує пошук категорії в базі даних за її унікальним ID. Повертає назву та опис, якщо категорія існує.",
            operationId = "findCategoryById",
            tags = {"Category", "Find by Id"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Категорію успішно знайдено.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CategoryResponse.class))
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
    public ResponseEntity<CategoryResponse> getCategoryById(
            @Parameter(description = "Унікальний ідентифікатор категорії", required = true, example = "1")
            @PathVariable Long id) {
        if (id < 0) {
            throw new BadRequestException("Category id is negative");
        }

        CategoryResponse category = service.getCategoryById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        return ResponseEntity.status(HttpStatus.OK).body(category);
    }

    @Operation(
            summary = "Оновлення даних існуючої категорії",
            description = "Повністю замінює дані існуючої категорії за її унікальним ID.",
            operationId = "updateCategory",
            tags = {"Category", "Update"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Категорію успішно оновлено.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CategoryResponse.class))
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
    public ResponseEntity<CategoryResponse> updateCategory(
            @Parameter(description = "Унікальний ідентифікатор категорії для оновлення", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Нові дані категорії", required = true)
            @RequestBody @Valid CategoryUpdateRequestDTO categoryDTO) {
        if (id < 0) {
            throw new BadRequestException("Category id is negative");
        }

        if (categoryDTO == null) {
            throw new BadRequestException("Category data is missing");
        }

        CategoryResponse updatedCategory = service.updateCategory(categoryDTO, id);
        return ResponseEntity.status(HttpStatus.OK).body(updatedCategory);
    }

    @Operation(
            summary = "Видалення категорії за ідентифікатором",
            description = "Видаляє категорію з бази даних. Повертає об'єкт видаленої категорії.",
            operationId = "deleteCategory",
            tags = {"Category", "Delete"}
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Категорію успішно видалено.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CategoryResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некоректний формат ID.",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Конфлікт (наприклад, категорія прив'язана до існуючих подій).",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFoundResponse"),
            @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalErrorResponse")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<CategoryResponse> deleteCategory(
            @Parameter(description = "Унікальний ідентифікатор категорії для видалення", required = true, example = "1")
            @PathVariable Long id) {
        if (id < 0) {
            throw new BadRequestException("Category id is negative");
        }
        CategoryResponse deletedCategory = service.deleteCategory(id);

        return ResponseEntity.status(HttpStatus.OK).body(deletedCategory);
    }
}
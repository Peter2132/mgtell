package com.example.demo.controller;

import com.example.demo.dto.CategoryDto;
import com.example.demo.model.Category;
import com.example.demo.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Категории", description = "API для управления категориями товаров")
@SecurityRequirement(name = "bearerAuth")
public class ApiCategoryController {
    private final CategoryService categoryService;

    @Operation(
            summary = "Получить все категории",
            description = "Возвращает список всех категорий товаров"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешное получение списка категорий"),
            @ApiResponse(responseCode = "401", description = "Требуется авторизация")
    })
    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    @Operation(
            summary = "Получить категорию по ID",
            description = "Возвращает информацию о категории по её идентификатору"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Категория найдена"),
            @ApiResponse(responseCode = "404", description = "Категория не найдена")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(
            @Parameter(description = "ID категории", required = true, example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(categoryService.getCategoryById(id));
    }

    @Operation(
            summary = "Создать новую категорию",
            description = "Создает новую категорию товаров. Доступно менеджерам и администраторам."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Категория успешно создана"),
            @ApiResponse(responseCode = "400", description = "Неверные данные в запросе"),
            @ApiResponse(responseCode = "409", description = "Категория с таким названием уже существует"),
            @ApiResponse(responseCode = "403", description = "Нет прав для выполнения операции")
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<Category> createCategory(
            @Parameter(description = "Данные для создания категории", required = true)
            @Valid @RequestBody CategoryDto categoryDto) {
        Category createdCategory = categoryService.createCategory(categoryDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCategory);
    }

    @Operation(
            summary = "Обновить категорию",
            description = "Обновляет информацию о существующей категории. Доступно менеджерам и администраторам."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Категория успешно обновлена"),
            @ApiResponse(responseCode = "400", description = "Неверные данные в запросе"),
            @ApiResponse(responseCode = "404", description = "Категория не найдена"),
            @ApiResponse(responseCode = "409", description = "Категория с таким названием уже существует"),
            @ApiResponse(responseCode = "403", description = "Нет прав для выполнения операции")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<Category> updateCategory(
            @Parameter(description = "ID категории для обновления", required = true, example = "1")
            @PathVariable Long id,

            @Parameter(description = "Обновленные данные категории", required = true)
            @Valid @RequestBody CategoryDto categoryDto) {
        Category updatedCategory = categoryService.updateCategory(id, categoryDto);
        return ResponseEntity.ok(updatedCategory);
    }

    @Operation(
            summary = "Удалить категорию",
            description = "Удаляет категорию по её ID. Нельзя удалить категорию, к которой привязаны товары. Доступно менеджерам и администраторам."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Категория успешно удалена"),
            @ApiResponse(responseCode = "404", description = "Категория не найдена"),
            @ApiResponse(responseCode = "400", description = "Нельзя удалить категорию с привязанными товарами"),
            @ApiResponse(responseCode = "403", description = "Нет прав для выполнения операции")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<Void> deleteCategory(
            @Parameter(description = "ID категории для удаления", required = true, example = "1")
            @PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Получить статистику по категориям",
            description = "Возвращает общее количество категорий. Доступно менеджерам и администраторам."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Статистика получена"),
            @ApiResponse(responseCode = "403", description = "Нет прав для выполнения операции")
    })
    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<?> getCategoryStats() {
        long totalCategories = categoryService.getTotalCategories();
        return ResponseEntity.ok("{\"totalCategories\":" + totalCategories + "}");
    }
}
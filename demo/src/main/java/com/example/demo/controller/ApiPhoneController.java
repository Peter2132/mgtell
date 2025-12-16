package com.example.demo.controller;

import com.example.demo.dto.PhoneDto;
import com.example.demo.model.Phone;
import com.example.demo.service.PhoneService;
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
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/phones")
@RequiredArgsConstructor
@Tag(name = "Телефоны", description = "API для управления телефонами")
@SecurityRequirement(name = "bearerAuth")
public class ApiPhoneController {
    private final PhoneService phoneService;

    @Operation(
            summary = "Получить все телефоны",
            description = "Возвращает список всех телефонов с возможностью фильтрации по бренду и поиска по модели"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешное получение списка"),
            @ApiResponse(responseCode = "401", description = "Требуется авторизация"),
            @ApiResponse(responseCode = "403", description = "Нет доступа")
    })
    @GetMapping
    public ResponseEntity<List<Phone>> getAllPhones(
            @Parameter(description = "Поисковый запрос (по модели телефона)")
            @RequestParam(required = false) String query,

            @Parameter(description = "ID бренда для фильтрации")
            @RequestParam(required = false) Long brandId) {

        List<Phone> phones;

        if (brandId != null && query != null && !query.isEmpty()) {

            phones = phoneService.getPhonesByBrand(brandId);

            phones = phones.stream()
                    .filter(phone -> phone.getModel().toLowerCase().contains(query.toLowerCase()))
                    .collect(Collectors.toList());
        } else if (brandId != null) {

            phones = phoneService.getPhonesByBrand(brandId);
        } else if (query != null && !query.isEmpty()) {

            phones = phoneService.searchPhones(query);
        } else {

            phones = phoneService.getAllPhones();
        }

        return ResponseEntity.ok(phones);
    }

    @Operation(
            summary = "Получить телефон по ID",
            description = "Возвращает подробную информацию о телефоне по его идентификатору"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Телефон найден"),
            @ApiResponse(responseCode = "404", description = "Телефон не найден")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Phone> getPhoneById(
            @Parameter(description = "ID телефона", required = true, example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(phoneService.getPhoneById(id));
    }

    @Operation(
            summary = "Создать новый телефон",
            description = "Создает новый телефон в каталоге магазина. Доступно только администраторам."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Телефон успешно создан"),
            @ApiResponse(responseCode = "400", description = "Неверные данные в запросе"),
            @ApiResponse(responseCode = "403", description = "Нет прав для выполнения операции")
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Phone> createPhone(
            @Parameter(description = "Данные для создания телефона", required = true)
            @Valid @RequestBody PhoneDto phoneDto) {
        Phone createdPhone = phoneService.createPhone(phoneDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdPhone);
    }

    @Operation(
            summary = "Обновить телефон",
            description = "Обновляет информацию о существующем телефоне. Доступно только администраторам."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Телефон успешно обновлен"),
            @ApiResponse(responseCode = "400", description = "Неверные данные в запросе"),
            @ApiResponse(responseCode = "404", description = "Телефон не найден"),
            @ApiResponse(responseCode = "403", description = "Нет прав для выполнения операции")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Phone> updatePhone(
            @Parameter(description = "ID телефона для обновления", required = true, example = "1")
            @PathVariable Long id,

            @Parameter(description = "Обновленные данные телефона", required = true)
            @Valid @RequestBody PhoneDto phoneDto) {
        Phone updatedPhone = phoneService.updatePhone(id, phoneDto);
        return ResponseEntity.ok(updatedPhone);
    }

    @Operation(
            summary = "Удалить телефон",
            description = "Удаляет телефон из каталога по его ID. Доступно только администраторам."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Телефон успешно удален"),
            @ApiResponse(responseCode = "404", description = "Телефон не найден"),
            @ApiResponse(responseCode = "403", description = "Нет прав для выполнения операции")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletePhone(
            @Parameter(description = "ID телефона для удаления", required = true, example = "1")
            @PathVariable Long id) {
        phoneService.deletePhone(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Поиск телефонов по запросу",
            description = "Ищет телефоны по названию модели (регистронезависимый поиск)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Результаты поиска"),
            @ApiResponse(responseCode = "400", description = "Не указан поисковый запрос")
    })
    @GetMapping("/search")
    public ResponseEntity<List<Phone>> searchPhones(
            @Parameter(description = "Поисковый запрос", required = true, example = "iPhone")
            @RequestParam String query) {
        return ResponseEntity.ok(phoneService.searchPhones(query));
    }

    @Operation(
            summary = "Получить телефоны по бренду",
            description = "Возвращает все телефоны определенного бренда"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список телефонов бренда"),
            @ApiResponse(responseCode = "404", description = "Бренд не найден")
    })
    @GetMapping("/brand/{brandId}")
    public ResponseEntity<List<Phone>> getPhonesByBrand(
            @Parameter(description = "ID бренда", required = true, example = "1")
            @PathVariable Long brandId) {
        return ResponseEntity.ok(phoneService.getPhonesByBrand(brandId));
    }

    @Operation(
            summary = "Получить телефоны по категории",
            description = "Возвращает все телефоны определенной категории"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список телефонов категории"),
            @ApiResponse(responseCode = "404", description = "Категория не найден")
    })
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Phone>> getPhonesByCategory(
            @Parameter(description = "ID категории", required = true, example = "1")
            @PathVariable Long categoryId) {
        return ResponseEntity.ok(phoneService.getPhonesByCategory(categoryId));
    }

    @Operation(
            summary = "Получить доступные телефоны",
            description = "Возвращает телефоны, которые есть в наличии (stock > 0)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список доступных телефонов")
    })
    @GetMapping("/available")
    public ResponseEntity<List<Phone>> getAvailablePhones() {
        return ResponseEntity.ok(phoneService.getAvailablePhones());
    }
}
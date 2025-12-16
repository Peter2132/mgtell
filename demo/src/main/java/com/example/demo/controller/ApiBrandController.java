package com.example.demo.controller;

import com.example.demo.dto.BrandDto;
import com.example.demo.model.Brand;
import com.example.demo.service.BrandService;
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
@RequestMapping("/api/v1/brands")
@RequiredArgsConstructor
@Tag(name = "Бренды", description = "API для управления брендами телефонов")
@SecurityRequirement(name = "bearerAuth")
public class ApiBrandController {
    private final BrandService brandService;

    @Operation(
            summary = "Получить все бренды",
            description = "Возвращает список всех брендов телефонов"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Успешное получение списка брендов"),
            @ApiResponse(responseCode = "401", description = "Требуется авторизация")
    })
    @GetMapping
    public ResponseEntity<List<Brand>> getAllBrands() {
        return ResponseEntity.ok(brandService.getAllBrands());
    }

    @Operation(
            summary = "Получить бренд по ID",
            description = "Возвращает информацию о бренде по его идентификатору"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Бренд найден"),
            @ApiResponse(responseCode = "404", description = "Бренд не найден")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Brand> getBrandById(
            @Parameter(description = "ID бренда", required = true, example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(brandService.getBrandById(id));
    }

    @Operation(
            summary = "Создать новый бренд",
            description = "Создает новый бренд телефонов. Доступно менеджерам и администраторам."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Бренд успешно создан"),
            @ApiResponse(responseCode = "400", description = "Неверные данные в запросе"),
            @ApiResponse(responseCode = "409", description = "Бренд с таким названием уже существует"),
            @ApiResponse(responseCode = "403", description = "Нет прав для выполнения операции")
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<Brand> createBrand(
            @Parameter(description = "Данные для создания бренда", required = true)
            @Valid @RequestBody BrandDto brandDto) {
        Brand createdBrand = brandService.createBrand(brandDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdBrand);
    }

    @Operation(
            summary = "Обновить бренд",
            description = "Обновляет информацию о существующем бренде. Доступно менеджерам и администраторам."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Бренд успешно обновлен"),
            @ApiResponse(responseCode = "400", description = "Неверные данные в запросе"),
            @ApiResponse(responseCode = "404", description = "Бренд не найден"),
            @ApiResponse(responseCode = "409", description = "Бренд с таким названием уже существует"),
            @ApiResponse(responseCode = "403", description = "Нет прав для выполнения операции")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<Brand> updateBrand(
            @Parameter(description = "ID бренда для обновления", required = true, example = "1")
            @PathVariable Long id,

            @Parameter(description = "Обновленные данные бренда", required = true)
            @Valid @RequestBody BrandDto brandDto) {
        Brand updatedBrand = brandService.updateBrand(id, brandDto);
        return ResponseEntity.ok(updatedBrand);
    }

    @Operation(
            summary = "Удалить бренд",
            description = "Удаляет бренд по его ID. Нельзя удалить бренд, к которому привязаны товары. Доступно менеджерам и администраторам."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Бренд успешно удален"),
            @ApiResponse(responseCode = "404", description = "Бренд не найден"),
            @ApiResponse(responseCode = "400", description = "Нельзя удалить бренд с привязанными товарами"),
            @ApiResponse(responseCode = "403", description = "Нет прав для выполнения операции")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<Void> deleteBrand(
            @Parameter(description = "ID бренда для удаления", required = true, example = "1")
            @PathVariable Long id) {
        brandService.deleteBrand(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Получить статистику по брендам",
            description = "Возвращает общее количество брендов. Доступно менеджерам и администраторам."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Статистика получена"),
            @ApiResponse(responseCode = "403", description = "Нет прав для выполнения операции")
    })
    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public ResponseEntity<?> getBrandStats() {
        long totalBrands = brandService.getTotalBrands();
        List<Brand> topBrands = brandService.getTopBrandsByPhoneCount();

        return ResponseEntity.ok(String.format(
                "{\"totalBrands\":%d,\"topBrands\":%d}",
                totalBrands,
                Math.min(topBrands.size(), 5) // Топ 5 брендов
        ));
    }

    @Operation(
            summary = "Поиск брендов по названию",
            description = "Ищет бренды по названию (регистронезависимый поиск)"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Результаты поиска"),
            @ApiResponse(responseCode = "400", description = "Не указан поисковый запрос")
    })
    @GetMapping("/search")
    public ResponseEntity<List<Brand>> searchBrands(
            @Parameter(description = "Поисковый запрос", required = true, example = "apple")
            @RequestParam String query) {
        List<Brand> allBrands = brandService.getAllBrands();
        List<Brand> filteredBrands = allBrands.stream()
                .filter(brand -> brand.getName().toLowerCase().contains(query.toLowerCase()))
                .toList();
        return ResponseEntity.ok(filteredBrands);
    }
}
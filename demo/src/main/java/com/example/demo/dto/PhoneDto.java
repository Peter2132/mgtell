package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Schema(description = "DTO для телефона")
public class PhoneDto {
    @Schema(description = "ID телефона", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Модель телефона", example = "iPhone 15 Pro", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "Название модели не может быть пустым")
    private String model;

    @Schema(description = "Цена", example = "99990.00", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Цена не может быть пустой")
    @DecimalMin(value = "0.0", inclusive = false, message = "Цена должна быть больше 0")
    private BigDecimal price;

    @Schema(description = "Цвет", example = "Титан")
    private String color;

    @Schema(description = "Объем памяти (GB)", example = "256")
    private Integer storage;

    @Schema(description = "Оперативная память (GB)", example = "8")
    private Integer ram;

    @Schema(description = "Размер экрана", example = "6.1\"")
    private String screenSize;

    @Schema(description = "Камера", example = "48 Мп")
    private String camera;

    @Schema(description = "Батарея", example = "3274 mAh")
    private String battery;

    @Schema(description = "Процессор", example = "A17 Pro")
    private String processor;

    @Schema(description = "Операционная система", example = "iOS 17")
    private String os;

    @Schema(description = "Количество на складе", example = "50")
    @Min(value = 0, message = "Количество на складе не может быть отрицательным")
    private Integer stock;

    @Schema(description = "ID бренда", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Бренд не может быть пустым")
    private Long brandId;

    @Schema(description = "ID категории", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Категория не может быть пустой")
    private Long categoryId;
}
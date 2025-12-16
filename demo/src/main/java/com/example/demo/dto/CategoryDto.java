package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Data Transfer Object для категории")
public class CategoryDto {

    @Schema(
            description = "Уникальный идентификатор категории",
            example = "1",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    private Long id;

    @Schema(
            description = "Название категории",
            example = "Смартфоны",
            requiredMode = Schema.RequiredMode.REQUIRED,
            maxLength = 100
    )
    @NotEmpty(message = "Название категории не может быть пустым")
    @Size(max = 100, message = "Название категории не должно превышать 100 символов")
    private String name;

    @Schema(
            description = "Описание категории",
            example = "Мобильные телефоны с сенсорным экраном",
            maxLength = 500
    )
    @Size(max = 500, message = "Описание не должно превышать 500 символов")
    private String description;
}
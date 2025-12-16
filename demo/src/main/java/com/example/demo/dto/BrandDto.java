package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Data Transfer Object для бренда")
public class BrandDto {

    @Schema(
            description = "Уникальный идентификатор бренда",
            example = "1",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    private Long id;

    @Schema(
            description = "Название бренда",
            example = "Apple",
            requiredMode = Schema.RequiredMode.REQUIRED,
            maxLength = 100
    )
    @NotEmpty(message = "Название бренда не может быть пустым")
    @Size(max = 100, message = "Название бренда не должно превышать 100 символов")
    private String name;

    @Schema(
            description = "Страна происхождения",
            example = "США",
            maxLength = 50
    )
    @Size(max = 50, message = "Название страны не должно превышать 50 символов")
    private String country;

    @Schema(
            description = "Описание бренда",
            example = "Американская корпорация, производитель персональных и планшетных компьютеров, аудиоплееров, телефонов, smart-часов и программного обеспечения",
            maxLength = 1000
    )
    @Size(max = 1000, message = "Описание не должно превышать 1000 символов")
    private String description;
}
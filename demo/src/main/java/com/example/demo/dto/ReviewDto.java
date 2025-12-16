package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Data Transfer Object для отзыва")
public class ReviewDto {

    @Schema(
            description = "Уникальный идентификатор отзыва",
            example = "1",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    private Long id;

    @Schema(
            description = "Идентификатор пользователя, оставившего отзыв",
            example = "1"
    )
    private Long userId;

    @Schema(
            description = "Идентификатор телефона, к которому оставлен отзыв",
            example = "1"
    )
    private Long phoneId;

    @Schema(
            description = "Рейтинг от 1 до 5 звезд",
            example = "5",
            requiredMode = Schema.RequiredMode.REQUIRED,
            minimum = "1",
            maximum = "5"
    )
    @NotNull(message = "Рейтинг не может быть пустым")
    @Min(value = 1, message = "Рейтинг должен быть от 1 до 5")
    @Max(value = 5, message = "Рейтинг должен быть от 1 до 5")
    private Integer rating;

    @Schema(
            description = "Текстовый комментарий к отзыву",
            example = "Отличный телефон! Батарея держит долго.",
            maxLength = 1000
    )
    @Size(max = 1000, message = "Комментарий не должен превышать 1000 символов")
    private String comment;
}
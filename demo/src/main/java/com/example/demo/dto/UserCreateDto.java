package com.example.demo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.Set;

@Data
@Schema(description = "Data Transfer Object для создания пользователя")
public class UserCreateDto {

    @Schema(
            description = "Имя пользователя (логин)",
            example = "john_doe",
            requiredMode = Schema.RequiredMode.REQUIRED,
            minLength = 3,
            maxLength = 50
    )
    @NotEmpty(message = "Имя пользователя не может быть пустым")
    @Size(min = 3, max = 50, message = "Имя пользователя должно быть от 3 до 50 символов")
    private String username;

    @Schema(
            description = "Пароль пользователя",
            example = "securePassword123",
            requiredMode = Schema.RequiredMode.REQUIRED,
            minLength = 6
    )
    @NotEmpty(message = "Пароль не может быть пустым")
    @Size(min = 6, message = "Пароль должен быть не менее 6 символов")
    private String password;

    @Schema(
            description = "Полное имя пользователя",
            example = "Иван Иванов",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotEmpty(message = "Имя не может быть пустым")
    private String name;

    @Schema(
            description = "Email адрес",
            example = "user@example.com"
    )
    @Email(message = "Некорректный email")
    private String email;

    @Schema(description = "Номер телефона", example = "+7 (999) 123-45-67")
    private String phone;

    @Schema(description = "Адрес доставки", example = "г. Москва, ул. Тверская, д. 1")
    private String address;

    @Schema(
            description = "Набор ролей пользователя",
            example = "[\"ROLE_USER\", \"ROLE_MANAGER\"]"
    )
    private Set<String> roles;
}
package com.example.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegistrationDto {

    @NotEmpty(message = "Имя пользователя не может быть пустым")
    @Size(min = 3, max = 50, message = "Имя пользователя должно быть от 3 до 50 символов")
    @Pattern(regexp = "^[A-Za-z0-9_]+$",
            message = "Имя пользователя может содержать только латинские буквы, цифры и подчеркивание")
    private String username;

    @NotEmpty(message = "Пароль не может быть пустым")
    @Size(min = 6, message = "Пароль должен быть не менее 6 символов")
    private String password;

    @NotEmpty(message = "Подтверждение пароля не может быть пустым")
    private String confirmPassword;

    @NotEmpty(message = "Имя не может быть пустым")
    @Size(min = 2, max = 100, message = "Имя должно быть от 2 до 100 символов")
    @Pattern(regexp = "^[А-Яа-яA-Za-z\\s]+$",
            message = "Имя может содержать только буквы и пробелы")
    private String name;

    @Email(message = "Некорректный email")
    private String email;

    @Pattern(regexp = "^[\\d\\s+\\-()]{7,20}$",
            message = "Номер телефона может содержать только цифры, пробелы и символы: + - ( )")
    private String phone;

    @Size(max = 200, message = "Адрес не должен превышать 200 символов")
    private String address;
}
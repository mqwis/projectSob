package com.example.cursq.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Тело запроса регистрации и входа.
 * Для входа проверяется только пара логин/пароль, поэтому name необязателен.
 */
public class AuthRequest {

    @NotBlank(message = "Логин обязателен")
    @Size(max = 64, message = "Логин должен быть не длиннее 64 символов")
    private String login;

    @NotBlank(message = "Пароль обязателен")
    private String password;

    @Size(max = 128, message = "Имя должно быть не длиннее 128 символов")
    private String name;

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public String getName() {
        return name;
    }
}

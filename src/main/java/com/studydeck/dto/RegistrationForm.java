package com.studydeck.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Locale;

public class RegistrationForm {

    @NotBlank(message = "Введите email")
    @Email(message = "Введите корректный email")
    @Size(max = 254, message = "Email не длиннее 254 символов")
    private String email;

    @NotBlank(message = "Введите пароль")
    @Size(min = 12, max = 72, message = "Пароль должен содержать от 12 до 72 символов")
    private String password;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

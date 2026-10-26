package com.studydeck.controller;

import com.studydeck.dto.RegistrationForm;
import com.studydeck.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;

@Controller
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/register")
    public String showForm(@ModelAttribute("registrationForm") RegistrationForm form) {
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registrationForm") RegistrationForm form,
                           BindingResult errors, RedirectAttributes redirectAttributes) {
        if (!errors.hasFieldErrors("password")
                && form.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            errors.rejectValue("password", "password.tooLong", "Пароль не длиннее 72 байт в UTF-8");
        }
        if (errors.hasErrors()) {
            return "register";
        }
        if (!registrationService.register(form.getEmail(), form.getPassword())) {
            errors.rejectValue("email", "email.duplicate", "Этот email уже зарегистрирован");
            return "register";
        }
        redirectAttributes.addFlashAttribute("registered", true);
        return "redirect:/register";
    }
}

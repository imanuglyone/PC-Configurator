package com.example.pcconfigurator.controller;

import com.example.pcconfigurator.form.RegisterForm;
import com.example.pcconfigurator.service.AuditLogService;
import com.example.pcconfigurator.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final AuditLogService auditLogService;

    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getName())) {
            return "redirect:/components";
        }
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("registerForm")) {
            model.addAttribute("registerForm", new RegisterForm());
        }
        return "register";
    }

    @PostMapping("/register")
    public String register(
        @Valid @ModelAttribute("registerForm") RegisterForm form,
        BindingResult bindingResult,
        Model model
    ) {
        if (bindingResult.hasErrors()) {
            return "register";
        }
        var user = userService.register(form);
        auditLogService.log(user, "REGISTER", "USER", user.getId(), "Самостоятельная регистрация");
        model.addAttribute("registered", true);
        return "login";
    }
}

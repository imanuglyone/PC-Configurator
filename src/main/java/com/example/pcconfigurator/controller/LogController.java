package com.example.pcconfigurator.controller;

import com.example.pcconfigurator.service.AuditLogService;
import com.example.pcconfigurator.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class LogController {

    private final AuditLogService auditLogService;
    private final UserService userService;

    @GetMapping("/profile/logs")
    public String userLogs(org.springframework.security.core.Authentication authentication, Model model) {
        var user = userService.findByEmail(authentication.getName());
        model.addAttribute("logs", auditLogService.latestForUser(user.getId()));
        return "logs/profile";
    }

    @GetMapping("/admin/logs")
    public String adminLogs(Model model) {
        model.addAttribute("logs", auditLogService.latestAll());
        return "logs/admin";
    }
}

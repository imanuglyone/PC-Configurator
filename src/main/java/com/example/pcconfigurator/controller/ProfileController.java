package com.example.pcconfigurator.controller;

import com.example.pcconfigurator.service.AuditLogService;
import com.example.pcconfigurator.service.BuildService;
import com.example.pcconfigurator.service.CartService;
import com.example.pcconfigurator.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;
    private final BuildService buildService;
    private final AuditLogService auditLogService;
    private final CartService cartService;

    @GetMapping
    public String profile(Authentication authentication, HttpSession session, Model model) {
        var user = userService.findByEmail(authentication.getName());
        var builds = buildService.findForUser(authentication.getName());
        var logs = auditLogService.latestForUser(user.getId());

        model.addAttribute("user", user);
        model.addAttribute("buildCount", builds.size());
        model.addAttribute("logCount", logs.size());
        model.addAttribute("cartCount", cartService.totalCount(session));
        return "profile/index";
    }
}

package com.example.pcconfigurator.controller;

import com.example.pcconfigurator.service.CartService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAttributes {

    private final CartService cartService;

    @ModelAttribute
    public void addCommon(Model model, Authentication authentication, HttpSession session) {
        boolean authenticated = authentication != null
            && authentication.isAuthenticated()
            && !"anonymousUser".equals(authentication.getName());
        model.addAttribute("isAuthenticated", authenticated);
        if (authenticated) {
            model.addAttribute("cartCount", cartService.totalCount(session));
        }
    }
}

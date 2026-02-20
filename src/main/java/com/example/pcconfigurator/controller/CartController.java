package com.example.pcconfigurator.controller;

import com.example.pcconfigurator.exception.BusinessValidationException;
import com.example.pcconfigurator.form.CartCheckoutForm;
import com.example.pcconfigurator.service.BuildService;
import com.example.pcconfigurator.service.CartService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final BuildService buildService;

    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        model.addAttribute("items", cartService.viewItems(session));
        model.addAttribute("totalPrice", cartService.totalPrice(session));
        if (!model.containsAttribute("checkoutForm")) {
            CartCheckoutForm form = new CartCheckoutForm();
            form.setName("Сборка из корзины");
            model.addAttribute("checkoutForm", form);
        }
        return "cart/view";
    }

    @PostMapping("/add")
    public String addItem(
        @RequestParam("componentId") Long componentId,
        @RequestParam(value = "qty", defaultValue = "1") Integer qty,
        @RequestParam(value = "redirect", required = false) String redirect,
        HttpSession session,
        RedirectAttributes redirectAttributes
    ) {
        cartService.addItem(session, componentId, qty);
        redirectAttributes.addFlashAttribute("success", "Товар добавлен в корзину");
        return redirect != null && !redirect.isBlank() ? "redirect:" + redirect : "redirect:/components";
    }

    @PostMapping("/items/{componentId}/qty")
    public String updateQty(
        @PathVariable Long componentId,
        @RequestParam("qty") Integer qty,
        HttpSession session,
        RedirectAttributes redirectAttributes
    ) {
        try {
            cartService.updateQty(session, componentId, qty);
            redirectAttributes.addFlashAttribute("success", "Количество обновлено");
        } catch (BusinessValidationException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/items/{componentId}/remove")
    public String removeItem(@PathVariable Long componentId, HttpSession session) {
        cartService.removeItem(session, componentId);
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clear(HttpSession session) {
        cartService.clear(session);
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    public String checkout(
        @Valid @ModelAttribute("checkoutForm") CartCheckoutForm form,
        BindingResult bindingResult,
        Authentication authentication,
        HttpSession session,
        RedirectAttributes redirectAttributes,
        Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("items", cartService.viewItems(session));
            model.addAttribute("totalPrice", cartService.totalPrice(session));
            return "cart/view";
        }
        if (cartService.isEmpty(session)) {
            redirectAttributes.addFlashAttribute("error", "Корзина пуста");
            return "redirect:/cart";
        }

        try {
            var build = buildService.createFromCart(authentication.getName(), form, cartService.snapshot(session));
            cartService.clear(session);
            redirectAttributes.addFlashAttribute("success", "Сборка успешно создана из корзины");
            return "redirect:/builds/" + build.getId();
        } catch (BusinessValidationException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cart";
        }
    }
}

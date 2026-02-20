package com.example.pcconfigurator.controller;

import com.example.pcconfigurator.form.ComponentForm;
import com.example.pcconfigurator.service.ComponentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/components")
@RequiredArgsConstructor
public class AdminComponentController {

    private final ComponentService componentService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("components", componentService.listAllAdmin());
        return "admin/components/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        if (!model.containsAttribute("componentForm")) {
            model.addAttribute("componentForm", new ComponentForm());
        }
        model.addAttribute("categories", componentService.categories());
        model.addAttribute("editMode", false);
        return "admin/components/form";
    }

    @PostMapping("/new")
    public String create(
        @Valid @ModelAttribute("componentForm") ComponentForm form,
        BindingResult bindingResult,
        org.springframework.security.core.Authentication authentication,
        Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", componentService.categories());
            model.addAttribute("editMode", false);
            return "admin/components/form";
        }
        componentService.create(form, authentication.getName());
        return "redirect:/admin/components";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("componentForm", componentService.toForm(componentService.findById(id)));
        model.addAttribute("componentId", id);
        model.addAttribute("categories", componentService.categories());
        model.addAttribute("editMode", true);
        return "admin/components/form";
    }

    @PostMapping("/{id}/edit")
    public String update(
        @PathVariable Long id,
        @Valid @ModelAttribute("componentForm") ComponentForm form,
        BindingResult bindingResult,
        org.springframework.security.core.Authentication authentication,
        Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("componentId", id);
            model.addAttribute("categories", componentService.categories());
            model.addAttribute("editMode", true);
            return "admin/components/form";
        }
        componentService.update(id, form, authentication.getName());
        return "redirect:/admin/components";
    }

    @PostMapping("/{id}/deactivate")
    public String deactivate(@PathVariable Long id, org.springframework.security.core.Authentication authentication) {
        componentService.deactivate(id, authentication.getName());
        return "redirect:/admin/components";
    }
}

package com.example.pcconfigurator.controller;

import com.example.pcconfigurator.form.CompatibilityRuleForm;
import com.example.pcconfigurator.service.CompatibilityRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/rules")
@RequiredArgsConstructor
public class AdminRuleController {

    private final CompatibilityRuleService ruleService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("rules", ruleService.list());
        return "admin/rules/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        if (!model.containsAttribute("ruleForm")) {
            model.addAttribute("ruleForm", new CompatibilityRuleForm());
        }
        model.addAttribute("severities", com.example.pcconfigurator.entity.Severity.values());
        return "admin/rules/form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("ruleForm") CompatibilityRuleForm form, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("severities", com.example.pcconfigurator.entity.Severity.values());
            return "admin/rules/form";
        }
        ruleService.create(form);
        return "redirect:/admin/rules";
    }
}

package com.example.pcconfigurator.controller;

import com.example.pcconfigurator.entity.Build;
import com.example.pcconfigurator.entity.ComponentCategoryName;
import com.example.pcconfigurator.exception.BusinessValidationException;
import com.example.pcconfigurator.form.BuildForm;
import com.example.pcconfigurator.form.BuildItemForm;
import com.example.pcconfigurator.service.BuildService;
import com.example.pcconfigurator.service.ComponentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/builds")
@RequiredArgsConstructor
public class BuildController {

    private final BuildService buildService;
    private final ComponentService componentService;

    @GetMapping
    public String list(Authentication authentication, Model model) {
        model.addAttribute("builds", buildService.findForUser(authentication.getName()));
        return "builds/list";
    }

    @GetMapping("/new")
    public String newBuildForm(Model model) {
        if (!model.containsAttribute("buildForm")) {
            model.addAttribute("buildForm", new BuildForm());
        }
        return "builds/new";
    }

    @PostMapping("/new")
    public String createBuild(
        @Valid @ModelAttribute("buildForm") BuildForm form,
        BindingResult bindingResult,
        Authentication authentication
    ) {
        if (bindingResult.hasErrors()) {
            return "builds/new";
        }
        Build build = buildService.create(authentication.getName(), form);
        return "redirect:/builds/" + build.getId();
    }

    @GetMapping("/{id}")
    public String viewBuild(@PathVariable Long id, Authentication authentication, Model model) {
        Build build = buildService.findAccessible(id, authentication.getName(), isAdmin(authentication));
        model.addAttribute("build", build);
        model.addAttribute("compatibility", buildService.evaluateCompatibility(build));
        return "builds/view";
    }

    @GetMapping("/{id}/preview")
    public String previewBuild(@PathVariable Long id, Authentication authentication, Model model) {
        Build build = buildService.findAccessible(id, authentication.getName(), isAdmin(authentication));
        model.addAttribute("build", build);
        return "builds/preview";
    }

    @GetMapping("/{id}/edit")
    public String editBuild(
        @PathVariable Long id,
        @RequestParam(value = "category", required = false) ComponentCategoryName category,
        Authentication authentication,
        Model model
    ) {
        Build build = buildService.findAccessible(id, authentication.getName(), isAdmin(authentication));
        ComponentCategoryName selected = category != null ? category : ComponentCategoryName.CPU;

        model.addAttribute("build", build);
        model.addAttribute("categories", componentService.categories());
        model.addAttribute("selectedCategory", selected);
        model.addAttribute("components", componentService.listCatalog(selected, null));
        model.addAttribute("itemForm", new BuildItemForm());
        return "builds/edit";
    }

    @PostMapping("/{id}/items")
    public String addItem(
        @PathVariable Long id,
        @Valid @ModelAttribute("itemForm") BuildItemForm form,
        BindingResult bindingResult,
        Authentication authentication,
        RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Некорректные данные компонента");
            return "redirect:/builds/" + id + "/edit";
        }
        try {
            buildService.addItem(id, form, authentication.getName(), isAdmin(authentication));
        } catch (BusinessValidationException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/builds/" + id + "/edit";
    }

    @PostMapping("/{id}/items/{itemId}/qty")
    public String updateQty(
        @PathVariable Long id,
        @PathVariable Long itemId,
        @RequestParam("qty") Integer qty,
        Authentication authentication,
        RedirectAttributes redirectAttributes
    ) {
        try {
            buildService.updateQty(id, itemId, qty, authentication.getName(), isAdmin(authentication));
        } catch (BusinessValidationException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/builds/" + id + "/edit";
    }

    @PostMapping("/{id}/items/{itemId}/delete")
    public String removeItem(
        @PathVariable Long id,
        @PathVariable Long itemId,
        Authentication authentication
    ) {
        buildService.removeItem(id, itemId, authentication.getName(), isAdmin(authentication));
        return "redirect:/builds/" + id + "/edit";
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
            .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}

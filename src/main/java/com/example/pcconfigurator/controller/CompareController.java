package com.example.pcconfigurator.controller;

import com.example.pcconfigurator.dto.CompareProfile;
import com.example.pcconfigurator.entity.Build;
import com.example.pcconfigurator.service.AuditLogService;
import com.example.pcconfigurator.service.BuildService;
import com.example.pcconfigurator.service.ComparisonService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class CompareController {

    private final BuildService buildService;
    private final ComparisonService comparisonService;
    private final AuditLogService auditLogService;

    @GetMapping("/compare")
    public String compare(
        @RequestParam(value = "ids", required = false) List<String> idsRaw,
        @RequestParam(value = "profile", defaultValue = "VALUE") CompareProfile profile,
        Authentication authentication,
        Model model
    ) {
        List<Build> ownBuilds = buildService.findForUser(authentication.getName());
        List<Long> selectedIds = new ArrayList<>();
        if (idsRaw != null) {
            try {
                selectedIds = idsRaw.stream()
                    .flatMap(value -> Arrays.stream(value.split(",")))
                    .map(String::trim)
                    .filter(value -> !value.isBlank())
                    .map(Long::valueOf)
                    .distinct()
                    .toList();
            } catch (NumberFormatException ex) {
                model.addAttribute("compareError", "Некорректный формат ID сборок");
            }
        }

        model.addAttribute("availableBuilds", ownBuilds);
        model.addAttribute("profiles", CompareProfile.values());
        model.addAttribute("selectedProfile", profile);
        model.addAttribute("selectedIds", selectedIds);

        if (selectedIds.isEmpty()) {
            return "compare";
        }

        if (selectedIds.size() < 2 || selectedIds.size() > 4) {
            model.addAttribute("compareError", "Для сравнения выберите от 2 до 4 сборок");
            return "compare";
        }

        List<Build> builds = buildService.findAccessibleByIds(selectedIds, authentication.getName(), isAdmin(authentication));
        model.addAttribute("result", comparisonService.compare(builds, profile));

        auditLogService.logByEmail(authentication.getName(), "COMPARE_BUILDS", "BUILD", null,
            "ids=" + selectedIds + ", profile=" + profile);
        return "compare";
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
            .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}

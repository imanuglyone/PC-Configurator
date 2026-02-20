package com.example.pcconfigurator.controller;

import com.example.pcconfigurator.dto.ComponentApiDto;
import com.example.pcconfigurator.entity.ComponentCategoryName;
import com.example.pcconfigurator.service.ComponentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/components")
@RequiredArgsConstructor
public class ApiComponentController {

    private final ComponentService componentService;

    @GetMapping
    public List<ComponentApiDto> components(@RequestParam(value = "category", required = false) ComponentCategoryName category) {
        return componentService.listCatalog(category, null).stream()
            .map(component -> ComponentApiDto.builder()
                .id(component.getId())
                .category(component.getCategory().getName())
                .vendor(component.getVendor())
                .model(component.getModel())
                .price(component.getPrice())
                .active(component.isActive())
                .specs(componentService.specsAsMap(component))
                .build())
            .toList();
    }
}

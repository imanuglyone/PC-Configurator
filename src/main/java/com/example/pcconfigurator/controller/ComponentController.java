package com.example.pcconfigurator.controller;

import com.example.pcconfigurator.entity.Component;
import com.example.pcconfigurator.entity.ComponentCategoryName;
import com.example.pcconfigurator.service.ComponentService;
import com.example.pcconfigurator.service.PriceHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/components")
@RequiredArgsConstructor
public class ComponentController {

    private final ComponentService componentService;
    private final PriceHistoryService priceHistoryService;

    @GetMapping
    public String list(
        @RequestParam(value = "category", required = false) ComponentCategoryName category,
        @RequestParam(value = "q", required = false) String query,
        Model model
    ) {
        model.addAttribute("components", componentService.listCatalog(category, query));
        model.addAttribute("categories", componentService.categories());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("query", query == null ? "" : query);
        return "components/list";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        Component component = componentService.findById(id);
        model.addAttribute("component", component);
        model.addAttribute("specs", componentService.specsAsMap(component));
        model.addAttribute("priceHistory", priceHistoryService.getHistory(id));
        model.addAttribute("priceChange", priceHistoryService.describeChange30Days(id));
        return "components/detail";
    }
}

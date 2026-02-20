package com.example.pcconfigurator.service;

import com.example.pcconfigurator.entity.*;
import com.example.pcconfigurator.exception.EntityNotFoundException;
import com.example.pcconfigurator.form.ComponentForm;
import com.example.pcconfigurator.repository.ComponentCategoryRepository;
import com.example.pcconfigurator.repository.ComponentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComponentService {

    private final ComponentRepository componentRepository;
    private final ComponentCategoryRepository categoryRepository;
    private final PriceHistoryService priceHistoryService;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public List<Component> listCatalog(ComponentCategoryName category, String query) {
        List<Component> components;
        if (query != null && !query.isBlank()) {
            components = componentRepository.searchActive(query.trim());
        } else if (category != null) {
            components = componentRepository.findByCategory_NameAndActiveTrueOrderByVendorAscModelAsc(category);
        } else {
            components = componentRepository.findByActiveTrueOrderByVendorAscModelAsc();
        }

        if (category != null && (query != null && !query.isBlank())) {
            return components.stream().filter(c -> c.getCategory().getName() == category).toList();
        }
        return components;
    }

    @Transactional(readOnly = true)
    public List<Component> listAllAdmin() {
        return componentRepository.findAllByOrderByIdAsc().stream()
            .sorted(Comparator.comparing((Component c) -> c.getCategory().getName().name())
                .thenComparing(Component::getVendor)
                .thenComparing(Component::getModel))
            .toList();
    }

    @Transactional(readOnly = true)
    public Component findById(Long id) {
        return componentRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Компонент не найден: id=" + id));
    }

    @Transactional(readOnly = true)
    public Map<String, String> specsAsMap(Component component) {
        Map<String, String> map = new LinkedHashMap<>();
        component.getSpecs().forEach(spec -> map.put(spec.getSpecKey(), spec.getSpecValue()));
        return map;
    }

    @Transactional(readOnly = true)
    public List<ComponentCategoryName> categories() {
        return Arrays.asList(ComponentCategoryName.values());
    }

    @Transactional
    public Component create(ComponentForm form, String adminEmail) {
        Component component = new Component();
        applyForm(component, form);
        component.setCreatedAt(LocalDateTime.now());
        Component saved = componentRepository.save(component);
        priceHistoryService.capture(saved);
        auditLogService.logByEmail(adminEmail, "ADMIN_CREATE_COMPONENT", "COMPONENT", saved.getId(),
            saved.getVendor() + " " + saved.getModel());
        log.info("Admin created component id={} by={}", saved.getId(), adminEmail);
        return saved;
    }

    @Transactional
    public Component update(Long id, ComponentForm form, String adminEmail) {
        Component component = findById(id);
        BigDecimal oldPrice = component.getPrice();
        applyForm(component, form);
        Component saved = componentRepository.save(component);
        if (oldPrice == null || oldPrice.compareTo(saved.getPrice()) != 0) {
            priceHistoryService.capture(saved);
        }
        auditLogService.logByEmail(adminEmail, "ADMIN_UPDATE_COMPONENT", "COMPONENT", saved.getId(),
            saved.getVendor() + " " + saved.getModel());
        log.info("Admin updated component id={} by={}", saved.getId(), adminEmail);
        return saved;
    }

    @Transactional
    public void deactivate(Long id, String adminEmail) {
        Component component = findById(id);
        component.setActive(false);
        componentRepository.save(component);
        auditLogService.logByEmail(adminEmail, "ADMIN_UPDATE_COMPONENT", "COMPONENT", component.getId(),
            "Deactivated component");
        log.info("Admin deactivated component id={} by={}", component.getId(), adminEmail);
    }

    @Transactional(readOnly = true)
    public ComponentForm toForm(Component component) {
        ComponentForm form = new ComponentForm();
        form.setCategory(component.getCategory().getName());
        form.setVendor(component.getVendor());
        form.setModel(component.getModel());
        form.setPrice(component.getPrice());
        form.setImageUrl(component.getImageUrl());
        form.setActive(component.isActive());
        String specs = component.getSpecs().stream()
            .map(spec -> spec.getSpecKey() + "=" + spec.getSpecValue())
            .reduce((a, b) -> a + "\n" + b)
            .orElse("");
        form.setSpecsInput(specs);
        return form;
    }

    private void applyForm(Component component, ComponentForm form) {
        ComponentCategory category = categoryRepository.findByName(form.getCategory())
            .orElseThrow(() -> new EntityNotFoundException("Категория не найдена: " + form.getCategory()));

        component.setCategory(category);
        component.setVendor(form.getVendor().trim());
        component.setModel(form.getModel().trim());
        component.setPrice(form.getPrice());
        component.setImageUrl(form.getImageUrl());
        component.setActive(form.isActive());

        component.getSpecs().clear();
        parseSpecs(form.getSpecsInput()).forEach((key, value) -> {
            ComponentSpec spec = new ComponentSpec();
            spec.setComponent(component);
            spec.setSpecKey(key);
            spec.setSpecValue(value);
            component.getSpecs().add(spec);
        });
    }

    private Map<String, String> parseSpecs(String specsInput) {
        if (specsInput == null || specsInput.isBlank()) {
            return Map.of();
        }
        Map<String, String> map = new LinkedHashMap<>();
        String[] lines = specsInput.split("\\R");
        for (String line : lines) {
            if (line == null || line.isBlank() || !line.contains("=")) {
                continue;
            }
            String[] parts = line.split("=", 2);
            String key = parts[0].trim();
            String value = parts[1].trim();
            if (!key.isBlank() && !value.isBlank()) {
                map.put(key, value);
            }
        }
        return map;
    }
}

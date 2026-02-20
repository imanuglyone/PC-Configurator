package com.example.pcconfigurator.service;

import com.example.pcconfigurator.dto.CompatibilityResultDto;
import com.example.pcconfigurator.entity.*;
import com.example.pcconfigurator.repository.CompatibilityRuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompatibilityServiceTest {

    @Mock
    private CompatibilityRuleRepository ruleRepository;

    private CompatibilityService compatibilityService;

    @BeforeEach
    void setUp() {
        when(ruleRepository.findAll()).thenReturn(List.of());
        compatibilityService = new CompatibilityService(ruleRepository);
    }

    @Test
    void socketMismatch() {
        Build build = build(List.of(
            item(component(ComponentCategoryName.CPU, Map.of("socket", "AM4", "tdp", "65")), 1),
            item(component(ComponentCategoryName.MOTHERBOARD, Map.of("socket", "LGA1700", "ram_type", "DDR4", "max_ram_mhz", "3200", "form_factor", "ATX", "m2_slots", "1", "sata_ports", "4")), 1)
        ));

        CompatibilityResultDto result = compatibilityService.evaluate(build);

        assertThat(result.getIssues()).anyMatch(i -> "CPU_SOCKET_MISMATCH".equals(i.getCode()));
        assertThat(result.isCompatible()).isFalse();
    }

    @Test
    void ramTypeMismatch() {
        Build build = build(List.of(
            item(component(ComponentCategoryName.MOTHERBOARD, Map.of("socket", "AM4", "ram_type", "DDR4", "max_ram_mhz", "3200", "form_factor", "ATX", "m2_slots", "1", "sata_ports", "4")), 1),
            item(component(ComponentCategoryName.RAM, Map.of("ram_type", "DDR5", "size_gb", "16", "speed_mhz", "5200")), 1)
        ));

        CompatibilityResultDto result = compatibilityService.evaluate(build);

        assertThat(result.getIssues()).anyMatch(i -> "RAM_TYPE_MISMATCH".equals(i.getCode()));
        assertThat(result.isCompatible()).isFalse();
    }

    @Test
    void gpuTooLong() {
        Build build = build(List.of(
            item(component(ComponentCategoryName.GPU, Map.of("length_mm", "350", "tdp", "250")), 1),
            item(component(ComponentCategoryName.CASE, Map.of("max_gpu_length_mm", "330", "supported_form_factors", "ATX,mATX")), 1)
        ));

        CompatibilityResultDto result = compatibilityService.evaluate(build);

        assertThat(result.getIssues()).anyMatch(i -> "GPU_TOO_LONG".equals(i.getCode()));
        assertThat(result.isCompatible()).isFalse();
    }

    @Test
    void psuInsufficientHeadroomWarning() {
        Build build = build(List.of(
            item(component(ComponentCategoryName.CPU, Map.of("tdp", "120")), 1),
            item(component(ComponentCategoryName.GPU, Map.of("tdp", "300")), 1),
            item(component(ComponentCategoryName.PSU, Map.of("watt", "550")), 1)
        ));

        CompatibilityResultDto result = compatibilityService.evaluate(build);

        assertThat(result.getIssues()).anyMatch(i -> "PSU_INSUFFICIENT_HEADROOM".equals(i.getCode()) && i.getSeverity() == Severity.WARNING);
    }

    @Test
    void m2SlotsOverflow() {
        Build build = build(List.of(
            item(component(ComponentCategoryName.MOTHERBOARD, Map.of("socket", "AM4", "ram_type", "DDR4", "max_ram_mhz", "3200", "form_factor", "ATX", "m2_slots", "1", "sata_ports", "4")), 1),
            item(component(ComponentCategoryName.STORAGE, Map.of("type", "M2", "is_ssd", "true")), 2)
        ));

        CompatibilityResultDto result = compatibilityService.evaluate(build);

        assertThat(result.getIssues()).anyMatch(i -> "STORAGE_PORTS_LIMIT".equals(i.getCode()));
        assertThat(result.isCompatible()).isFalse();
    }

    @Test
    void mbFormFactorMismatch() {
        Build build = build(List.of(
            item(component(ComponentCategoryName.MOTHERBOARD, Map.of("form_factor", "ATX", "ram_type", "DDR4", "max_ram_mhz", "3200", "m2_slots", "1", "sata_ports", "4")), 1),
            item(component(ComponentCategoryName.CASE, Map.of("supported_form_factors", "mATX,ITX", "max_gpu_length_mm", "350")), 1)
        ));

        CompatibilityResultDto result = compatibilityService.evaluate(build);

        assertThat(result.getIssues()).anyMatch(i -> "MB_CASE_FORM_FACTOR".equals(i.getCode()));
        assertThat(result.isCompatible()).isFalse();
    }

    private Build build(List<BuildItem> items) {
        Build build = new Build();
        build.setId(1L);
        build.setItems(new java.util.LinkedHashSet<>(items));
        items.forEach(item -> item.setBuild(build));
        return build;
    }

    private BuildItem item(Component component, int qty) {
        BuildItem item = new BuildItem();
        item.setComponent(component);
        item.setCategory(component.getCategory());
        item.setQty(qty);
        return item;
    }

    private Component component(ComponentCategoryName categoryName, Map<String, String> specsMap) {
        ComponentCategory category = new ComponentCategory();
        category.setName(categoryName);

        Component component = new Component();
        component.setCategory(category);

        java.util.Set<ComponentSpec> specs = specsMap.entrySet().stream().map(entry -> {
            ComponentSpec spec = new ComponentSpec();
            spec.setComponent(component);
            spec.setSpecKey(entry.getKey());
            spec.setSpecValue(entry.getValue());
            return spec;
        }).collect(Collectors.toCollection(java.util.LinkedHashSet::new));

        component.setSpecs(specs);
        return component;
    }
}

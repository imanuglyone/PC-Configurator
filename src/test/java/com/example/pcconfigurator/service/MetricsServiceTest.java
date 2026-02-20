package com.example.pcconfigurator.service;

import com.example.pcconfigurator.dto.BuildMetricsDto;
import com.example.pcconfigurator.entity.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class MetricsServiceTest {

    private final MetricsService metricsService = new MetricsService();

    @Test
    void priceCalcWithQty() {
        Component storage = component(ComponentCategoryName.STORAGE, new BigDecimal("70"), Map.of("type", "SATA", "is_ssd", "true", "size_gb", "1000"));
        Component psu = component(ComponentCategoryName.PSU, new BigDecimal("85"), Map.of("watt", "650"));

        Build build = build(List.of(item(storage, 2), item(psu, 1)));
        BuildMetricsDto metrics = metricsService.calculate(build);

        assertThat(metrics.getTotalPrice()).isEqualByComparingTo("225.00");
    }

    @Test
    void powerCalc() {
        Component cpu = component(ComponentCategoryName.CPU, new BigDecimal("180"), Map.of("tdp", "65", "benchmark_score", "22000"));
        Component gpu = component(ComponentCategoryName.GPU, new BigDecimal("280"), Map.of("tdp", "170", "benchmark_score", "17000"));

        Build build = build(List.of(item(cpu, 1), item(gpu, 1)));
        BuildMetricsDto metrics = metricsService.calculate(build);

        assertThat(metrics.getTotalPower()).isEqualTo(295);
    }

    @Test
    void performanceScoreWithSsdBonus() {
        Component cpu = component(ComponentCategoryName.CPU, new BigDecimal("180"), Map.of("tdp", "65", "benchmark_score", "20000"));
        Component gpu = component(ComponentCategoryName.GPU, new BigDecimal("280"), Map.of("tdp", "200", "benchmark_score", "15000"));
        Component ram = component(ComponentCategoryName.RAM, new BigDecimal("95"), Map.of("size_gb", "32", "speed_mhz", "3600", "ram_type", "DDR4"));
        Component ssd = component(ComponentCategoryName.STORAGE, new BigDecimal("95"), Map.of("type", "M2", "is_ssd", "true", "size_gb", "1000"));

        Build build = build(List.of(item(cpu, 1), item(gpu, 1), item(ram, 1), item(ssd, 1)));
        BuildMetricsDto metrics = metricsService.calculate(build);

        // 20000*0.45 + 15000*0.45 + 32*0.05 + 10 = 15761.6 -> 15762
        assertThat(metrics.getPerformanceScore()).isEqualTo(15762);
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

    private Component component(ComponentCategoryName categoryName, BigDecimal price, Map<String, String> specsMap) {
        ComponentCategory category = new ComponentCategory();
        category.setName(categoryName);

        Component component = new Component();
        component.setCategory(category);
        component.setPrice(price);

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

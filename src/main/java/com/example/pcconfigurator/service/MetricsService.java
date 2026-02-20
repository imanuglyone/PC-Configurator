package com.example.pcconfigurator.service;

import com.example.pcconfigurator.dto.BuildMetricsDto;
import com.example.pcconfigurator.entity.Build;
import com.example.pcconfigurator.entity.BuildItem;
import com.example.pcconfigurator.entity.Component;
import com.example.pcconfigurator.entity.ComponentCategoryName;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.List;

/**
 * Calculates analytical build metrics used in UI, API and build comparison.
 * <p>
 * Metric formulas are intentionally deterministic for coursework demo:
 * <ul>
 *   <li>total_price = sum(component.price * qty)</li>
 *   <li>total_power = cpu.tdp + gpu.tdp + 60</li>
 *   <li>performance_score = round(cpu_benchmark*0.45 + gpu_benchmark*0.45 + ram_gb*0.05 + (hasSSD ? 10 : 0))</li>
 *   <li>perf_per_price = performance_score / total_price with 3 decimals</li>
 * </ul>
 */
@Slf4j
@Service
public class MetricsService {

    public BuildMetricsDto calculate(Build build) {
        List<BuildItem> items = build.getItems().stream().toList();

        BigDecimal totalPrice = items.stream()
            .map(item -> item.getComponent().getPrice().multiply(BigDecimal.valueOf(item.getQty())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        Component cpu = single(items, ComponentCategoryName.CPU);
        Component gpu = single(items, ComponentCategoryName.GPU);

        int cpuTdp = specInt(cpu, "tdp", 0);
        int gpuTdp = specInt(gpu, "tdp", 0);
        int totalPower = cpuTdp + gpuTdp + 60;

        int cpuBenchmark = specInt(cpu, "benchmark_score", 0);
        int gpuBenchmark = specInt(gpu, "benchmark_score", 0);
        int ramGb = totalRamGb(items);
        boolean hasSsd = hasSsd(items);

        double scoreRaw = cpuBenchmark * 0.45
            + gpuBenchmark * 0.45
            + ramGb * 0.05
            + (hasSsd ? 10 : 0);
        int performanceScore = (int) Math.round(scoreRaw);

        BigDecimal perfPerPrice = BigDecimal.ZERO;
        if (totalPrice.compareTo(BigDecimal.ZERO) > 0) {
            perfPerPrice = BigDecimal.valueOf(performanceScore)
                .divide(totalPrice, 3, RoundingMode.HALF_UP);
        }

        BuildMetricsDto dto = BuildMetricsDto.builder()
            .totalPrice(totalPrice)
            .totalPower(totalPower)
            .performanceScore(performanceScore)
            .perfPerPrice(perfPerPrice)
            .build();

        log.info("Metrics calculated buildId={} totalPrice={} totalPower={} score={} ppp={}",
            build.getId(), totalPrice, totalPower, performanceScore, perfPerPrice);
        return dto;
    }

    private Component single(Collection<BuildItem> items, ComponentCategoryName categoryName) {
        return items.stream()
            .filter(item -> item.getCategory().getName() == categoryName)
            .map(BuildItem::getComponent)
            .findFirst()
            .orElse(null);
    }

    private int totalRamGb(Collection<BuildItem> items) {
        return items.stream()
            .filter(item -> item.getCategory().getName() == ComponentCategoryName.RAM)
            .mapToInt(item -> specInt(item.getComponent(), "size_gb", 0) * item.getQty())
            .sum();
    }

    private boolean hasSsd(Collection<BuildItem> items) {
        return items.stream()
            .filter(item -> item.getCategory().getName() == ComponentCategoryName.STORAGE)
            .anyMatch(item -> Boolean.parseBoolean(spec(item.getComponent(), "is_ssd", "false")));
    }

    private String spec(Component component, String key, String fallback) {
        if (component == null || component.getSpecs() == null) {
            return fallback;
        }
        return component.getSpecs().stream()
            .filter(spec -> key.equalsIgnoreCase(spec.getSpecKey()))
            .map(spec -> spec.getSpecValue().trim())
            .findFirst()
            .orElse(fallback);
    }

    private int specInt(Component component, String key, int fallback) {
        try {
            return Integer.parseInt(spec(component, key, String.valueOf(fallback)));
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}

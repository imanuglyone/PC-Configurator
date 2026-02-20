package com.example.pcconfigurator.service;

import com.example.pcconfigurator.dto.CompatibilityResultDto;
import com.example.pcconfigurator.dto.IssueDto;
import com.example.pcconfigurator.entity.*;
import com.example.pcconfigurator.repository.CompatibilityRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Evaluates build compatibility using a mixed approach:
 * explicit code checks for core constraints + dynamic rule records from DB.
 * <p>
 * Code checks cover critical technical constraints with deterministic issue codes.
 * DB rules allow extending checks without Java code changes and are useful for demos.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CompatibilityService {

    private final CompatibilityRuleRepository ruleRepository;

    @Transactional(readOnly = true)
    public CompatibilityResultDto evaluate(Build build) {
        List<IssueDto> issues = new ArrayList<>();
        List<String> recommendations = new ArrayList<>();
        Map<ComponentCategoryName, List<BuildItem>> byCategory = groupByCategory(build.getItems());

        Component cpu = single(byCategory, ComponentCategoryName.CPU);
        Component motherboard = single(byCategory, ComponentCategoryName.MOTHERBOARD);
        Component gpu = single(byCategory, ComponentCategoryName.GPU);
        Component psu = single(byCategory, ComponentCategoryName.PSU);
        Component pcCase = single(byCategory, ComponentCategoryName.CASE);

        checkCpuSocket(cpu, motherboard, issues);
        checkRamCompatibility(byCategory.getOrDefault(ComponentCategoryName.RAM, List.of()), motherboard, issues);
        checkGpuCase(gpu, pcCase, issues);
        checkFormFactor(motherboard, pcCase, issues);
        checkPsuHeadroom(cpu, gpu, psu, issues, recommendations);
        checkStorageLimits(byCategory.getOrDefault(ComponentCategoryName.STORAGE, List.of()), motherboard, issues);
        applyDynamicRules(byCategory, issues);
        buildRecommendations(byCategory, recommendations);

        boolean compatible = issues.stream().noneMatch(i -> i.getSeverity() == Severity.ERROR);
        CompatibilityResultDto result = CompatibilityResultDto.builder()
            .issues(issues)
            .compatible(compatible)
            .recommendations(recommendations)
            .build();

        long errors = issues.stream().filter(i -> i.getSeverity() == Severity.ERROR).count();
        long warnings = issues.stream().filter(i -> i.getSeverity() == Severity.WARNING).count();
        log.info("Compatibility checked buildId={} compatible={} errors={} warnings={}",
            build.getId(), compatible, errors, warnings);
        return result;
    }

    private void checkCpuSocket(Component cpu, Component motherboard, List<IssueDto> issues) {
        if (cpu == null || motherboard == null) {
            return;
        }
        String cpuSocket = spec(cpu, "socket", "");
        String mbSocket = spec(motherboard, "socket", "");
        if (!cpuSocket.equalsIgnoreCase(mbSocket)) {
            issues.add(issue(Severity.ERROR, "CPU_SOCKET_MISMATCH",
                "Сокет процессора не совпадает с сокетом материнской платы",
                "CPU socket=" + cpuSocket + ", MB socket=" + mbSocket));
        }
    }

    private void checkRamCompatibility(List<BuildItem> ramItems, Component motherboard, List<IssueDto> issues) {
        if (ramItems.isEmpty() || motherboard == null) {
            return;
        }
        String mbRamType = spec(motherboard, "ram_type", "");
        int mbMaxRamMhz = specInt(motherboard, "max_ram_mhz", Integer.MAX_VALUE);

        for (BuildItem item : ramItems) {
            Component ram = item.getComponent();
            String ramType = spec(ram, "ram_type", "");
            if (!mbRamType.equalsIgnoreCase(ramType)) {
                issues.add(issue(Severity.ERROR, "RAM_TYPE_MISMATCH",
                    "Тип оперативной памяти не поддерживается материнской платой",
                    "RAM type=" + ramType + ", MB RAM type=" + mbRamType));
            }
            int ramSpeed = specInt(ram, "speed_mhz", 0);
            if (ramSpeed > mbMaxRamMhz) {
                issues.add(issue(Severity.WARNING, "RAM_SPEED_DOWNCLOCK",
                    "Частота RAM выше лимита материнской платы и будет снижена",
                    "RAM speed=" + ramSpeed + "MHz, MB max=" + mbMaxRamMhz + "MHz"));
            }
        }
    }

    private void checkGpuCase(Component gpu, Component pcCase, List<IssueDto> issues) {
        if (gpu == null || pcCase == null) {
            return;
        }
        int gpuLength = specInt(gpu, "length_mm", 0);
        int caseLimit = specInt(pcCase, "max_gpu_length_mm", Integer.MAX_VALUE);
        if (gpuLength > caseLimit) {
            issues.add(issue(Severity.ERROR, "GPU_TOO_LONG",
                "Видеокарта не помещается в корпус по длине",
                "GPU length=" + gpuLength + "mm, case limit=" + caseLimit + "mm"));
        }
    }

    private void checkFormFactor(Component motherboard, Component pcCase, List<IssueDto> issues) {
        if (motherboard == null || pcCase == null) {
            return;
        }
        String formFactor = spec(motherboard, "form_factor", "");
        String supported = spec(pcCase, "supported_form_factors", "");
        Set<String> supportedSet = Arrays.stream(supported.split(","))
            .map(String::trim)
            .filter(v -> !v.isBlank())
            .map(String::toUpperCase)
            .collect(java.util.stream.Collectors.toSet());
        if (!supportedSet.contains(formFactor.toUpperCase())) {
            issues.add(issue(Severity.ERROR, "MB_CASE_FORM_FACTOR",
                "Форм-фактор материнской платы не поддерживается корпусом",
                "MB form factor=" + formFactor + ", case supports=" + supported));
        }
    }

    private void checkPsuHeadroom(Component cpu, Component gpu, Component psu, List<IssueDto> issues, List<String> recommendations) {
        if (psu == null) {
            return;
        }
        int cpuTdp = specInt(cpu, "tdp", 0);
        int gpuTdp = specInt(gpu, "tdp", 0);
        int required = (int) Math.ceil((cpuTdp + gpuTdp + 60) * 1.3);
        int psuWatt = specInt(psu, "watt", 0);
        if (psuWatt < required) {
            issues.add(issue(Severity.WARNING, "PSU_INSUFFICIENT_HEADROOM",
                "Блоку питания не хватает запаса по мощности",
                "PSU watt=" + psuWatt + ", recommended minimum=" + required));
            recommendations.add("Рекомендуется блок питания от " + required + "W.");
        }
    }

    private void checkStorageLimits(List<BuildItem> storageItems, Component motherboard, List<IssueDto> issues) {
        if (storageItems.isEmpty() || motherboard == null) {
            return;
        }
        int m2Slots = specInt(motherboard, "m2_slots", 0);
        int sataPorts = specInt(motherboard, "sata_ports", 0);

        int m2Count = 0;
        int sataCount = 0;
        for (BuildItem item : storageItems) {
            String type = spec(item.getComponent(), "type", "").toUpperCase();
            if ("M2".equals(type)) {
                m2Count += item.getQty();
            } else if ("SATA".equals(type)) {
                sataCount += item.getQty();
            }
        }

        if (m2Count > m2Slots) {
            issues.add(issue(Severity.ERROR, "STORAGE_PORTS_LIMIT",
                "На материнской плате недостаточно слотов M.2",
                "Required M2 devices=" + m2Count + ", available slots=" + m2Slots));
        }
        if (sataCount > sataPorts) {
            issues.add(issue(Severity.ERROR, "STORAGE_PORTS_LIMIT",
                "На материнской плате недостаточно SATA-портов",
                "Required SATA devices=" + sataCount + ", available ports=" + sataPorts));
        }
    }

    private void applyDynamicRules(Map<ComponentCategoryName, List<BuildItem>> byCategory, List<IssueDto> issues) {
        List<CompatibilityRule> rules = ruleRepository.findAll();
        if (rules.isEmpty()) {
            return;
        }
        Map<String, List<String>> specs = allSpecs(byCategory);
        for (CompatibilityRule rule : rules) {
            boolean leftMatched = specs.getOrDefault(rule.getLeftKey(), List.of()).stream()
                .anyMatch(v -> v.equalsIgnoreCase(rule.getLeftValue()));
            boolean rightMatched = specs.getOrDefault(rule.getRightKey(), List.of()).stream()
                .anyMatch(v -> v.equalsIgnoreCase(rule.getRightValue()));
            if (leftMatched && !rightMatched) {
                issues.add(issue(rule.getSeverity(), "RULE_" + rule.getId(), rule.getMessage(),
                    rule.getLeftKey() + "=" + rule.getLeftValue() + " требует "
                        + rule.getRightKey() + "=" + rule.getRightValue()));
            }
        }
    }

    private void buildRecommendations(Map<ComponentCategoryName, List<BuildItem>> byCategory, List<String> recommendations) {
        int totalRam = byCategory.getOrDefault(ComponentCategoryName.RAM, List.of()).stream()
            .mapToInt(i -> specInt(i.getComponent(), "size_gb", 0) * i.getQty())
            .sum();
        if (totalRam > 0 && totalRam < 16) {
            recommendations.add("Для игровых задач рекомендуется минимум 16 ГБ RAM.");
        }

        boolean hasSsd = byCategory.getOrDefault(ComponentCategoryName.STORAGE, List.of()).stream()
            .anyMatch(i -> Boolean.parseBoolean(spec(i.getComponent(), "is_ssd", "false")));
        if (!hasSsd) {
            recommendations.add("Добавьте SSD для более быстрой загрузки системы и приложений.");
        }
    }

    private Map<ComponentCategoryName, List<BuildItem>> groupByCategory(Collection<BuildItem> items) {
        return items.stream().collect(java.util.stream.Collectors.groupingBy(i -> i.getCategory().getName()));
    }

    private Component single(Map<ComponentCategoryName, List<BuildItem>> byCategory, ComponentCategoryName categoryName) {
        return byCategory.getOrDefault(categoryName, List.of()).stream()
            .map(BuildItem::getComponent)
            .findFirst()
            .orElse(null);
    }

    private Map<String, List<String>> allSpecs(Map<ComponentCategoryName, List<BuildItem>> byCategory) {
        Map<String, List<String>> map = new HashMap<>();
        byCategory.values().stream()
            .flatMap(Collection::stream)
            .map(BuildItem::getComponent)
            .forEach(component -> component.getSpecs().forEach(spec ->
                map.computeIfAbsent(spec.getSpecKey(), k -> new ArrayList<>()).add(spec.getSpecValue())));
        return map;
    }

    private String spec(Component component, String key, String fallback) {
        if (component == null || component.getSpecs() == null) {
            return fallback;
        }
        return component.getSpecs().stream()
            .filter(spec -> key.equalsIgnoreCase(spec.getSpecKey()))
            .map(ComponentSpec::getSpecValue)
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

    private IssueDto issue(Severity severity, String code, String message, String details) {
        return IssueDto.builder()
            .severity(severity)
            .code(code)
            .message(message)
            .details(details)
            .build();
    }
}

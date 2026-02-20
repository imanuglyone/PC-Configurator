package com.example.pcconfigurator.service;

import com.example.pcconfigurator.dto.*;
import com.example.pcconfigurator.entity.Build;
import com.example.pcconfigurator.entity.BuildMetric;
import com.example.pcconfigurator.exception.BusinessValidationException;
import com.example.pcconfigurator.util.MoneyFormatter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * Compares 2-4 builds across key metrics and calculates winner by selected profile.
 * <p>
 * Profile strategies:
 * <ul>
 *   <li>BUDGET: minimal total price</li>
 *   <li>PERFORMANCE: maximal performance score</li>
 *   <li>VALUE: maximal performance per price</li>
 *   <li>EFFICIENCY: maximal (performance_score / total_power)</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ComparisonService {

    private final MoneyFormatter money;

    public CompareResultDto compare(List<Build> builds, CompareProfile profile) {
        if (builds.size() < 2 || builds.size() > 4) {
            throw new BusinessValidationException("Сравнение поддерживает от 2 до 4 сборок");
        }

        List<CompareBuildSummaryDto> buildSummaries = builds.stream()
            .map(build -> CompareBuildSummaryDto.builder()
                .id(build.getId())
                .name(build.getName())
                .build())
            .toList();

        List<CompareRowDto> rows = List.of(
            row("Общая цена", builds, build -> money.rub(metric(build).getTotalPrice())),
            row("Потребление (Вт)", builds, build -> money.integer(metric(build).getTotalPower())),
            row("Performance score", builds, build -> money.integer(metric(build).getPerformanceScore())),
            row("Производительность/цена", builds, build -> money.perRub(metric(build).getPerfPerPrice()))
        );

        Build winner = selectWinner(builds, profile);
        List<String> notes = new ArrayList<>();
        notes.add("Победитель по профилю " + profile + ": " + winner.getName());
        notes.add("Сравнение выполнено по актуальным пересчитанным метрикам.");

        CompareResultDto dto = CompareResultDto.builder()
            .builds(buildSummaries)
            .tableRows(rows)
            .winnerBuildId(winner.getId())
            .profile(profile)
            .notes(notes)
            .build();

        log.info("Compared builds={} profile={} winner={}",
            builds.stream().map(Build::getId).toList(), profile, winner.getId());
        return dto;
    }

    private Build selectWinner(List<Build> builds, CompareProfile profile) {
        return switch (profile) {
            case BUDGET -> builds.stream()
                .min(Comparator.comparing(build -> metric(build).getTotalPrice()))
                .orElseThrow();
            case PERFORMANCE -> builds.stream()
                .max(Comparator.comparingInt(build -> metric(build).getPerformanceScore()))
                .orElseThrow();
            case VALUE -> builds.stream()
                .max(Comparator.comparing(build -> metric(build).getPerfPerPrice()))
                .orElseThrow();
            case EFFICIENCY -> builds.stream()
                .max(Comparator.comparing(this::efficiency))
                .orElseThrow();
        };
    }

    private BigDecimal efficiency(Build build) {
        BuildMetric metric = metric(build);
        if (metric.getTotalPower() == null || metric.getTotalPower() <= 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(metric.getPerformanceScore())
            .divide(BigDecimal.valueOf(metric.getTotalPower()), 3, RoundingMode.HALF_UP);
    }

    private CompareRowDto row(String title, List<Build> builds, java.util.function.Function<Build, String> valueGetter) {
        Map<Long, String> values = new LinkedHashMap<>();
        for (Build build : builds) {
            values.put(build.getId(), valueGetter.apply(build));
        }
        return CompareRowDto.builder().metric(title).values(values).build();
    }

    private BuildMetric metric(Build build) {
        if (build.getMetrics() == null) {
            throw new BusinessValidationException("У сборки " + build.getId() + " отсутствуют метрики. Пересчитайте сборку.");
        }
        return build.getMetrics();
    }
}

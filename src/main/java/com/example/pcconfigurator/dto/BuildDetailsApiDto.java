package com.example.pcconfigurator.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class BuildDetailsApiDto {
    private Long id;
    private String name;
    private String description;
    private List<BuildItemDto> items;
    private BuildMetricsDto metrics;
    private CompatibilityResultDto compatibility;
}

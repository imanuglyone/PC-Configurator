package com.example.pcconfigurator.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CompareBuildSummaryDto {
    private Long id;
    private String name;
}

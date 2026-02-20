package com.example.pcconfigurator.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class CompareResultDto {
    private List<CompareBuildSummaryDto> builds;
    private List<CompareRowDto> tableRows;
    private Long winnerBuildId;
    private CompareProfile profile;
    private List<String> notes;
}

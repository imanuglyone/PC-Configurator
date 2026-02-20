package com.example.pcconfigurator.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class CompatibilityResultDto {
    private List<IssueDto> issues;
    private boolean compatible;
    private List<String> recommendations;
}

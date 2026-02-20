package com.example.pcconfigurator.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class BuildVisualDto {
    private Long buildId;
    private String buildName;
    private boolean compatible;
    private List<IssueDto> issues;
    private List<VisualComponentDto> components;
}

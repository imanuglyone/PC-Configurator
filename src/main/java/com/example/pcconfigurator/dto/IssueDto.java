package com.example.pcconfigurator.dto;

import com.example.pcconfigurator.entity.Severity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class IssueDto {
    private Severity severity;
    private String code;
    private String message;
    private String details;
}

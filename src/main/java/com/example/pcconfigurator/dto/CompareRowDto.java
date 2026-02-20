package com.example.pcconfigurator.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
@Builder
public class CompareRowDto {
    private String metric;
    private Map<Long, String> values;
}

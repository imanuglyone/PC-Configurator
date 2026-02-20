package com.example.pcconfigurator.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
public class BuildMetricsDto {
    private BigDecimal totalPrice;
    private Integer totalPower;
    private Integer performanceScore;
    private BigDecimal perfPerPrice;
}

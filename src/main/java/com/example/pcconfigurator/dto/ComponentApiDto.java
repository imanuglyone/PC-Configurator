package com.example.pcconfigurator.dto;

import com.example.pcconfigurator.entity.ComponentCategoryName;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Map;

@Getter
@Setter
@Builder
public class ComponentApiDto {
    private Long id;
    private ComponentCategoryName category;
    private String vendor;
    private String model;
    private BigDecimal price;
    private boolean active;
    private Map<String, String> specs;
}

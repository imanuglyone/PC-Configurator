package com.example.pcconfigurator.dto;

import com.example.pcconfigurator.entity.ComponentCategoryName;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
@Builder
public class VisualComponentDto {
    private Long componentId;
    private ComponentCategoryName category;
    private String vendor;
    private String model;
    private Integer qty;
    private String imageUrl;
    private Map<String, String> specs;
}

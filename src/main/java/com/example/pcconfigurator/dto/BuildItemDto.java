package com.example.pcconfigurator.dto;

import com.example.pcconfigurator.entity.ComponentCategoryName;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class BuildItemDto {
    private Long itemId;
    private ComponentCategoryName category;
    private Long componentId;
    private String componentName;
    private Integer qty;
}

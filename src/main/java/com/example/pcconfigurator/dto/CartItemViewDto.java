package com.example.pcconfigurator.dto;

import com.example.pcconfigurator.entity.ComponentCategoryName;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
public class CartItemViewDto {
    private Long componentId;
    private String componentName;
    private ComponentCategoryName category;
    private BigDecimal unitPrice;
    private Integer qty;
    private BigDecimal lineTotal;
}

package com.example.pcconfigurator.form;

import com.example.pcconfigurator.entity.ComponentCategoryName;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ComponentForm {

    @NotNull
    private ComponentCategoryName category;

    @NotBlank
    @Size(max = 80)
    private String vendor;

    @NotBlank
    @Size(max = 120)
    private String model;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal price;

    @Size(max = 500)
    private String imageUrl;

    /**
     * One spec per line: key=value
     */
    private String specsInput;

    private boolean active = true;
}

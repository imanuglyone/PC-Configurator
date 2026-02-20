package com.example.pcconfigurator.form;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BuildItemForm {

    @NotNull
    private Long componentId;

    @Min(1)
    private Integer qty;
}

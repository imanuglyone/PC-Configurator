package com.example.pcconfigurator.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartCheckoutForm {

    @NotBlank
    @Size(max = 120)
    private String name;

    @Size(max = 1500)
    private String description;
}

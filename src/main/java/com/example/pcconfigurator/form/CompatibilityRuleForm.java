package com.example.pcconfigurator.form;

import com.example.pcconfigurator.entity.Severity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompatibilityRuleForm {

    @NotBlank
    @Size(max = 80)
    private String ruleType;

    @NotBlank
    @Size(max = 100)
    private String leftKey;

    @NotBlank
    @Size(max = 200)
    private String leftValue;

    @NotBlank
    @Size(max = 100)
    private String rightKey;

    @NotBlank
    @Size(max = 200)
    private String rightValue;

    @NotBlank
    @Size(max = 800)
    private String message;

    @NotNull
    private Severity severity;
}

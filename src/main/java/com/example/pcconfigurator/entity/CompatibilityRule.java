package com.example.pcconfigurator.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "compatibility_rules")
public class CompatibilityRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rule_type", nullable = false, length = 80)
    private String ruleType;

    @Column(name = "left_key", nullable = false, length = 100)
    private String leftKey;

    @Column(name = "left_value", nullable = false, length = 200)
    private String leftValue;

    @Column(name = "right_key", nullable = false, length = 100)
    private String rightKey;

    @Column(name = "right_value", nullable = false, length = 200)
    private String rightValue;

    @Column(nullable = false, length = 800)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Severity severity;
}

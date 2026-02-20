package com.example.pcconfigurator.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "build_metrics")
public class BuildMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "build_id", nullable = false, unique = true)
    private Build build;

    @Column(name = "total_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPrice;

    @Column(name = "total_power", nullable = false)
    private Integer totalPower;

    @Column(name = "performance_score", nullable = false)
    private Integer performanceScore;

    @Column(name = "perf_per_price", nullable = false, precision = 12, scale = 3)
    private BigDecimal perfPerPrice;
}

package com.example.pcconfigurator.repository;

import com.example.pcconfigurator.entity.BuildMetric;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BuildMetricRepository extends JpaRepository<BuildMetric, Long> {
    Optional<BuildMetric> findByBuild_Id(Long buildId);
}

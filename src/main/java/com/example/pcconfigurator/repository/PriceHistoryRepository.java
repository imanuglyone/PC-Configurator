package com.example.pcconfigurator.repository;

import com.example.pcconfigurator.entity.PriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {
    List<PriceHistory> findByComponent_IdOrderByCapturedAtDesc(Long componentId);
}

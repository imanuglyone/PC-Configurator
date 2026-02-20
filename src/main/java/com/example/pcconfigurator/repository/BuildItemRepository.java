package com.example.pcconfigurator.repository;

import com.example.pcconfigurator.entity.BuildItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BuildItemRepository extends JpaRepository<BuildItem, Long> {
}

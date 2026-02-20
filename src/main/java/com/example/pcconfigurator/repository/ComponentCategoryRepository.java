package com.example.pcconfigurator.repository;

import com.example.pcconfigurator.entity.ComponentCategory;
import com.example.pcconfigurator.entity.ComponentCategoryName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ComponentCategoryRepository extends JpaRepository<ComponentCategory, Long> {
    Optional<ComponentCategory> findByName(ComponentCategoryName name);
}

package com.example.pcconfigurator.repository;

import com.example.pcconfigurator.entity.Build;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BuildRepository extends JpaRepository<Build, Long> {

    @EntityGraph(attributePaths = {"user", "items", "items.component", "items.component.category", "items.component.specs", "metrics"})
    List<Build> findByUser_IdOrderByUpdatedAtDesc(Long userId);

    @Override
    @EntityGraph(attributePaths = {"user", "items", "items.component", "items.component.category", "items.component.specs", "metrics"})
    java.util.Optional<Build> findById(Long id);

    @EntityGraph(attributePaths = {"user", "items", "items.component", "items.component.category", "items.component.specs", "metrics"})
    List<Build> findByIdIn(List<Long> ids);
}

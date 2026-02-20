package com.example.pcconfigurator.repository;

import com.example.pcconfigurator.entity.Component;
import com.example.pcconfigurator.entity.ComponentCategoryName;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ComponentRepository extends JpaRepository<Component, Long> {

    @EntityGraph(attributePaths = {"category", "specs"})
    List<Component> findByActiveTrueOrderByVendorAscModelAsc();

    @EntityGraph(attributePaths = {"category", "specs"})
    List<Component> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = {"category", "specs"})
    List<Component> findByCategory_NameAndActiveTrueOrderByVendorAscModelAsc(ComponentCategoryName category);

    @EntityGraph(attributePaths = {"category", "specs"})
    @Query("""
        select c
        from Component c
        where c.active = true
          and (lower(c.vendor) like lower(concat('%', :query, '%'))
               or lower(c.model) like lower(concat('%', :query, '%')))
        order by c.vendor asc, c.model asc
        """)
    List<Component> searchActive(@Param("query") String query);

    @Override
    @EntityGraph(attributePaths = {"category", "specs"})
    java.util.Optional<Component> findById(Long id);
}

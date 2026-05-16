
package com.example.schedule.repository;

import com.example.schedule.entity.ShiftTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShiftTemplateRepository extends JpaRepository<ShiftTemplate, Long> {
    Optional<ShiftTemplate> findByCode(String code);
    List<ShiftTemplate> findAllByOrderByName();
    boolean existsByCode(String code);
}

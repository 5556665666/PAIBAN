
package com.example.schedule.repository;

import com.example.schedule.entity.OrganizationUnit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrganizationUnitRepository extends JpaRepository<OrganizationUnit, Long> {
    Optional<OrganizationUnit> findByCode(String code);
    List<OrganizationUnit> findByStatus(OrganizationUnit.Status status);
    List<OrganizationUnit> findByParentId(Long parentId);
    List<OrganizationUnit> findByType(OrganizationUnit.OrgType type);
    boolean existsByCode(String code);
}

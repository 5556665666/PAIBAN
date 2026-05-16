
package com.example.schedule.repository;

import com.example.schedule.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {
    Optional<Department> findByCode(String code);
    List<Department> findByOrgId(Long orgId);
    List<Department> findByStatus(Department.Status status);
    List<Department> findByParentId(Long parentId);
    boolean existsByCode(String code);
}

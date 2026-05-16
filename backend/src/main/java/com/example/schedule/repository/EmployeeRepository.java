
package com.example.schedule.repository;

import com.example.schedule.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmployeeNo(String employeeNo);
    List<Employee> findByStatus(Employee.Status status);
    List<Employee> findByMainPositionId(Long positionId);
    Page<Employee> findByStatus(Employee.Status status, Pageable pageable);
    boolean existsByEmployeeNo(String employeeNo);
}

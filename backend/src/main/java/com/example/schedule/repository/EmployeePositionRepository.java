
package com.example.schedule.repository;

import com.example.schedule.entity.EmployeePosition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeePositionRepository extends JpaRepository<EmployeePosition, EmployeePosition.EmployeePositionId> {
    List<EmployeePosition> findByIdEmployeeId(Long employeeId);
    List<EmployeePosition> findByIdPositionId(Long positionId);
    void deleteByIdEmployeeId(Long employeeId);
}

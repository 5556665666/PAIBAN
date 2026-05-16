
package com.example.schedule.repository;

import com.example.schedule.entity.EmployeeShiftTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeShiftTagRepository extends JpaRepository<EmployeeShiftTag, EmployeeShiftTag.EmployeeShiftTagId> {
    List<EmployeeShiftTag> findByIdEmployeeId(Long employeeId);
    void deleteByIdEmployeeId(Long employeeId);
}

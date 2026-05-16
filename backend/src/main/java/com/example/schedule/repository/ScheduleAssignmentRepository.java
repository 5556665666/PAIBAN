
package com.example.schedule.repository;

import com.example.schedule.entity.ScheduleAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ScheduleAssignmentRepository extends JpaRepository<ScheduleAssignment, Long> {
    List<ScheduleAssignment> findByVersionId(Long versionId);
    List<ScheduleAssignment> findByEmployeeId(Long employeeId);
    List<ScheduleAssignment> findByVersionIdAndEmployeeId(Long versionId, Long employeeId);
    List<ScheduleAssignment> findByVersionIdAndWorkDateBetween(Long versionId, LocalDate startDate, LocalDate endDate);
    List<ScheduleAssignment> findByVersionIdAndPositionId(Long versionId, Long positionId);
    void deleteByVersionId(Long versionId);

    @Query("SELECT a FROM ScheduleAssignment a WHERE a.employeeId = :employeeId AND a.workDate BETWEEN :startDate AND :endDate AND a.versionId IN :versionIds AND a.status <> 'CANCELLED'")
    List<ScheduleAssignment> findByEmployeeIdAndDateRangeAndVersionIds(
            @Param("employeeId") Long employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("versionIds") List<Long> versionIds);
}

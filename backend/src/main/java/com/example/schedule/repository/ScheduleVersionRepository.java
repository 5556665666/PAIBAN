
package com.example.schedule.repository;

import com.example.schedule.entity.ScheduleVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ScheduleVersionRepository extends JpaRepository<ScheduleVersion, Long> {
    List<ScheduleVersion> findByOrgId(Long orgId);
    List<ScheduleVersion> findByStatus(ScheduleVersion.Status status);
    List<ScheduleVersion> findByOrgIdAndStartDateBetween(Long orgId, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT MAX(sv.versionNumber) FROM ScheduleVersion sv WHERE sv.orgId = :orgId AND sv.startDate = :startDate AND sv.endDate = :endDate")
    Integer findMaxVersionNumber(@Param("orgId") Long orgId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    Optional<ScheduleVersion> findByOrgIdAndStartDateAndEndDateAndVersionNumber(Long orgId, LocalDate startDate, LocalDate endDate, Integer versionNumber);

    @Query("SELECT sv FROM ScheduleVersion sv WHERE sv.startDate <= :endDate AND sv.endDate >= :startDate AND sv.status IN :statuses ORDER BY sv.versionNumber DESC")
    List<ScheduleVersion> findVersionsCoveringDateRange(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("statuses") List<ScheduleVersion.Status> statuses);
}

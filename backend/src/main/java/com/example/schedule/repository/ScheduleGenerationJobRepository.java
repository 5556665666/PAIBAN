
package com.example.schedule.repository;

import com.example.schedule.entity.ScheduleGenerationJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScheduleGenerationJobRepository extends JpaRepository<ScheduleGenerationJob, String> {
    List<ScheduleGenerationJob> findByOrgId(Long orgId);
    List<ScheduleGenerationJob> findByStatus(ScheduleGenerationJob.Status status);
    List<ScheduleGenerationJob> findByCreatedBy(Long userId);
}

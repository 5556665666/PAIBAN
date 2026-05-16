
package com.example.schedule.repository;

import com.example.schedule.entity.PositionStaffing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PositionStaffingRepository extends JpaRepository<PositionStaffing, Long> {
    List<PositionStaffing> findByPositionId(Long positionId);
    List<PositionStaffing> findByShiftId(Long shiftId);
    Optional<PositionStaffing> findByPositionIdAndShiftId(Long positionId, Long shiftId);
}

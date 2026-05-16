
package com.example.schedule.repository;

import com.example.schedule.entity.LeaveRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    Optional<LeaveRequest> findByRequestNo(String requestNo);
    List<LeaveRequest> findByEmployeeId(Long employeeId);
    List<LeaveRequest> findByStatus(LeaveRequest.Status status);
    Page<LeaveRequest> findByStatus(LeaveRequest.Status status, Pageable pageable);
    List<LeaveRequest> findByEmployeeIdAndStatus(Long employeeId, LeaveRequest.Status status);
    List<LeaveRequest> findByStartDateBetween(LocalDate startDate, LocalDate endDate);
    List<LeaveRequest> findByStartDateBetweenAndStatus(LocalDate startDate, LocalDate endDate, LeaveRequest.Status status);
}

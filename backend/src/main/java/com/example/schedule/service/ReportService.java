
package com.example.schedule.service;

import com.example.schedule.dto.request.ReportExportRequest;
import com.example.schedule.dto.response.AttendanceReportResponse;
import com.example.schedule.dto.response.UtilizationReportResponse;
import com.example.schedule.entity.*;
import com.example.schedule.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {
    
    private final EmployeeRepository employeeRepository;
    private final ScheduleAssignmentRepository assignmentRepository;
    private final PositionRepository positionRepository;
    private final OrganizationUnitRepository organizationUnitRepository;
    
    public AttendanceReportResponse getAttendanceReport(Long orgId, LocalDate startDate, LocalDate endDate) {
        List<Employee> employees = employeeRepository.findByStatus(Employee.Status.ACTIVE);
        List<ScheduleAssignment> assignments = new ArrayList<>();
        
        if (startDate != null && endDate != null) {
            List<ScheduleVersion> versions = new ArrayList<>();
            assignments = assignmentRepository.findAll().stream()
                    .filter(a -> !a.getWorkDate().isBefore(startDate) && !a.getWorkDate().isAfter(endDate))
                    .collect(Collectors.toList());
        } else {
            assignments = assignmentRepository.findAll();
        }
        
        List<AttendanceReportResponse.EmployeeAttendanceDetail> details = new ArrayList<>();
        
        for (Employee employee : employees) {
            List<ScheduleAssignment> empAssignments = assignments.stream()
                    .filter(a -> a.getEmployeeId().equals(employee.getId()))
                    .collect(Collectors.toList());
            
            Long workDays = (long) empAssignments.size();
            Long absentDays = 0L;
            Long lateCount = 0L;
            
            String positionName = employee.getMainPositionId() != null
                    ? positionRepository.findById(employee.getMainPositionId()).map(Position::getName).orElse(null)
                    : null;
            
            details.add(AttendanceReportResponse.EmployeeAttendanceDetail.builder()
                    .employeeId(employee.getId())
                    .employeeName(employee.getName())
                    .employeeNo(employee.getEmployeeNo())
                    .positionName(positionName)
                    .workDays(workDays)
                    .absentDays(absentDays)
                    .lateCount(lateCount)
                    .attendanceRate(workDays > 0 ? 100.0 : 0.0)
                    .build());
        }
        
        Long totalEmployees = (long) employees.size();
        Long presentDays = details.stream().mapToLong(AttendanceReportResponse.EmployeeAttendanceDetail::getWorkDays).sum();
        Long absentDays = details.stream().mapToLong(AttendanceReportResponse.EmployeeAttendanceDetail::getAbsentDays).sum();
        Long lateCount = details.stream().mapToLong(AttendanceReportResponse.EmployeeAttendanceDetail::getLateCount).sum();
        
        String orgName = orgId != null 
                ? organizationUnitRepository.findById(orgId).map(OrganizationUnit::getName).orElse(null)
                : null;
        
        String period = startDate != null && endDate != null 
                ? startDate.toString() + " - " + endDate.toString()
                : "全部";
        
        return AttendanceReportResponse.builder()
                .orgId(orgId)
                .orgName(orgName)
                .period(period)
                .totalEmployees(totalEmployees)
                .presentDays(presentDays)
                .absentDays(absentDays)
                .lateCount(lateCount)
                .attendanceRate(totalEmployees > 0 ? (presentDays * 100.0) / (totalEmployees * 30) : 0.0)
                .employeeDetails(details)
                .build();
    }
    
    public UtilizationReportResponse getUtilizationReport(Long orgId, LocalDate startDate, LocalDate endDate) {
        List<Position> positions = positionRepository.findByStatus(Position.Status.ACTIVE);
        List<ScheduleAssignment> assignments = new ArrayList<>();
        
        if (startDate != null && endDate != null) {
            assignments = assignmentRepository.findAll().stream()
                    .filter(a -> !a.getWorkDate().isBefore(startDate) && !a.getWorkDate().isAfter(endDate))
                    .collect(Collectors.toList());
        } else {
            assignments = assignmentRepository.findAll();
        }
        
        List<UtilizationReportResponse.PositionUtilization> positionDetails = new ArrayList<>();
        
        for (Position position : positions) {
            List<ScheduleAssignment> posAssignments = assignments.stream()
                    .filter(a -> a.getPositionId().equals(position.getId()))
                    .collect(Collectors.toList());
            
            Long scheduledHours = (long) posAssignments.size() * 8;
            Long actualHours = scheduledHours;
            Long employeeCount = posAssignments.stream()
                    .map(ScheduleAssignment::getEmployeeId)
                    .distinct()
                    .count();
            
            positionDetails.add(UtilizationReportResponse.PositionUtilization.builder()
                    .positionId(position.getId())
                    .positionName(position.getName())
                    .scheduledHours(scheduledHours)
                    .actualHours(actualHours)
                    .employeeCount(employeeCount)
                    .utilization(employeeCount > 0 ? 100.0 : 0.0)
                    .build());
        }
        
        Long totalScheduledHours = positionDetails.stream().mapToLong(UtilizationReportResponse.PositionUtilization::getScheduledHours).sum();
        Long totalActualHours = positionDetails.stream().mapToLong(UtilizationReportResponse.PositionUtilization::getActualHours).sum();
        Double overallUtilization = totalScheduledHours > 0 ? (totalActualHours * 100.0) / totalScheduledHours : 0.0;
        
        String orgName = orgId != null 
                ? organizationUnitRepository.findById(orgId).map(OrganizationUnit::getName).orElse(null)
                : null;
        
        String period = startDate != null && endDate != null 
                ? startDate.toString() + " - " + endDate.toString()
                : "全部";
        
        return UtilizationReportResponse.builder()
                .orgId(orgId)
                .orgName(orgName)
                .period(period)
                .totalScheduledHours(totalScheduledHours)
                .totalActualHours(totalActualHours)
                .overallUtilization(overallUtilization)
                .averageWorkingHours(totalScheduledHours > 0 ? (double) totalScheduledHours / positions.size() : 0.0)
                .positionDetails(positionDetails)
                .build();
    }
    
    public String createExportJob(ReportExportRequest request) {
        String jobId = java.util.UUID.randomUUID().toString();
        
        log.info("创建导出任务: jobId={}, type={}", jobId, request.getReportType());
        
        return jobId;
    }
    
    public String getExportDownloadUrl(String jobId) {
        return "/download/reports/" + jobId + ".csv";
    }
}

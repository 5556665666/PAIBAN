
package com.example.schedule.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceReportResponse {
    
    private Long orgId;
    private String orgName;
    private String period;
    private Double attendanceRate;
    private Long totalEmployees;
    private Long presentDays;
    private Long absentDays;
    private Long lateCount;
    private Long earlyLeaveCount;
    private List<EmployeeAttendanceDetail> employeeDetails;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmployeeAttendanceDetail {
        private Long employeeId;
        private String employeeName;
        private String employeeNo;
        private String positionName;
        private Double attendanceRate;
        private Long workDays;
        private Long absentDays;
        private Long lateCount;
    }
}

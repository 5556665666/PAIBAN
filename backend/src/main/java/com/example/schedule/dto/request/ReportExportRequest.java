
package com.example.schedule.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportExportRequest {
    
    private String reportType;
    
    private Long orgId;
    
    private Long departmentId;
    
    private Long positionId;
    
    private Long employeeId;
    
    private LocalDate startDate;
    
    private LocalDate endDate;
    
    private String format;
}

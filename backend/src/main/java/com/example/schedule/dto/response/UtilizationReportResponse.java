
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
public class UtilizationReportResponse {
    
    private Long orgId;
    private String orgName;
    private String period;
    private Double overallUtilization;
    private Double averageWorkingHours;
    private Long totalScheduledHours;
    private Long totalActualHours;
    private List<PositionUtilization> positionDetails;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PositionUtilization {
        private Long positionId;
        private String positionName;
        private Double utilization;
        private Long scheduledHours;
        private Long actualHours;
        private Long employeeCount;
    }
}

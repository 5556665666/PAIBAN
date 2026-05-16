
package com.example.schedule.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleGenerationRequest {
    
    @NotNull(message = "组织ID不能为空")
    private Long orgId;
    
    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;
    
    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;
    
    private String strategy;
    
    private Boolean prioritizeHardConstraints;
    
    private Boolean enableRandomOptimization;
    
    private Integer randomSeed;
}

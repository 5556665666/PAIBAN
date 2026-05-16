
package com.example.schedule.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaveRequestCreateRequest {
    
    @NotNull(message = "类型不能为空")
    private String type;
    
    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;
    
    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;
    
    private LocalTime startTime;
    
    private LocalTime endTime;
    
    private String reason;
    
    private Long swapEmployeeId;
    
    private Long swapShiftId;
}

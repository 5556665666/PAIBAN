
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
public class ScheduleCopyRequest {
    
    @NotNull(message = "目标开始日期不能为空")
    private LocalDate targetStartDate;
    
    @NotNull(message = "目标结束日期不能为空")
    private LocalDate targetEndDate;
    
    private Boolean skipHolidays;
    
    private String conflictStrategy;
}

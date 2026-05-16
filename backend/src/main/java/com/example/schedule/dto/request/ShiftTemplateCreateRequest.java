
package com.example.schedule.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftTemplateCreateRequest {
    
    @NotBlank(message = "名称不能为空")
    private String name;
    
    @NotBlank(message = "编码不能为空")
    private String code;
    
    @NotNull(message = "开始时间不能为空")
    private String startTime;
    
    @NotNull(message = "结束时间不能为空")
    private String endTime;
    
    private Boolean isCrossDay;
    
    private Boolean isNightShift;
    
    private String color;
    
    private String description;
    
    private Integer breakDuration;
}

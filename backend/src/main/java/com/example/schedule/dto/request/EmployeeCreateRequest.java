
package com.example.schedule.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeCreateRequest {
    
    @NotBlank(message = "姓名不能为空")
    private String name;
    
    @NotBlank(message = "工号不能为空")
    private String employeeNo;
    
    private Long mainPositionId;
    
    private List<Long> positionIds;
    
    private List<String> shiftTags;
    
    private String phone;
    
    private String email;
    
    private String unavailableRules;
}

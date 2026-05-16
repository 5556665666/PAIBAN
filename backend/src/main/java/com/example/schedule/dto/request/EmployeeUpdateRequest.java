
package com.example.schedule.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeUpdateRequest {
    
    private String name;
    
    private Long mainPositionId;
    
    private List<Long> positionIds;
    
    private List<String> shiftTags;
    
    private String phone;
    
    private String email;
    
    private String unavailableRules;
    
    private String status;
}

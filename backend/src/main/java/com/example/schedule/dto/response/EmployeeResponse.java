
package com.example.schedule.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponse {
    
    private Long id;
    private String name;
    private String employeeNo;
    private Long mainPositionId;
    private String mainPositionName;
    private List<Long> positionIds;
    private List<String> positionNames;
    private List<String> shiftTags;
    private String phone;
    private String email;
    private String status;
    private String unavailableRules;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

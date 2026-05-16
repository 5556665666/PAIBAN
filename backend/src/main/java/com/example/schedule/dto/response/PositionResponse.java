
package com.example.schedule.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PositionResponse {
    
    private Long id;
    private String name;
    private String code;
    private Long departmentId;
    private String departmentName;
    private Integer level;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

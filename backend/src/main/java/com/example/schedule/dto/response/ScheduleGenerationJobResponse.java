
package com.example.schedule.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleGenerationJobResponse {
    
    private String id;
    private Long orgId;
    private String orgName;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private Integer progress;
    private String errorMessage;
    private Long createdBy;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

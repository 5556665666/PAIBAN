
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
public class ScheduleVersionResponse {
    
    private Long id;
    private String jobId;
    private Long orgId;
    private String orgName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer versionNumber;
    private String status;
    private LocalDateTime generatedAt;
    private LocalDateTime publishedAt;
    private Long sourceVersionId;
    private Long createdBy;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

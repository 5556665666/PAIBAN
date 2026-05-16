
package com.example.schedule.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftTemplateResponse {
    
    private Long id;
    private String name;
    private String code;
    private LocalTime startTime;
    private LocalTime endTime;
    private Boolean isCrossDay;
    private Boolean isNightShift;
    private String color;
    private String description;
    private Integer breakDuration;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

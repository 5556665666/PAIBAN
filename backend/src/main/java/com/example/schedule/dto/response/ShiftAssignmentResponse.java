package com.example.schedule.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftAssignmentResponse {

    private Long id;
    private Long versionId;
    private Long employeeId;
    private String employeeName;
    private String employeeNo;
    private Long positionId;
    private String positionName;
    private Long shiftId;
    private String shiftName;
    private String shiftCode;
    private String startTime;
    private String endTime;
    private Boolean isCrossDay;
    private Boolean isNightShift;
    private String color;
    private LocalDate workDate;
    private String status;
}

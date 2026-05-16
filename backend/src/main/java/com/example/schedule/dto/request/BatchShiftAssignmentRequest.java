package com.example.schedule.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchShiftAssignmentRequest {

    @NotNull(message = "版本ID不能为空")
    private Long versionId;

    private List<AssignmentItem> assignments;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AssignmentItem {
        @NotNull(message = "员工ID不能为空")
        private Long employeeId;

        @NotNull(message = "岗位ID不能为空")
        private Long positionId;

        @NotNull(message = "班次ID不能为空")
        private Long shiftId;

        @NotNull(message = "工作日期不能为空")
        private LocalDate workDate;
    }
}

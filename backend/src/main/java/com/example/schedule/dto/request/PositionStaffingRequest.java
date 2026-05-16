
package com.example.schedule.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PositionStaffingRequest {
    
    @NotNull(message = "岗位ID不能为空")
    private Long positionId;
    
    private List<StaffingDetail> staffingDetails;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StaffingDetail {
        private Long shiftId;
        private Integer minCount;
        private Integer targetCount;
        private Integer maxCount;
    }
}

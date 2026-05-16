
package com.example.schedule.controller;

import com.example.schedule.common.ApiResponse;
import com.example.schedule.dto.request.PositionStaffingRequest;
import com.example.schedule.entity.PositionStaffing;
import com.example.schedule.service.PositionStaffingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/positions")
@RequiredArgsConstructor
@Tag(name = "岗位编制", description = "岗位编制配置")
public class PositionStaffingController {
    
    private final PositionStaffingService positionStaffingService;
    
    @GetMapping("/{positionId}/staffing")
    @Operation(summary = "获取岗位编制", description = "根据岗位ID获取编制配置")
    public ApiResponse<List<PositionStaffing>> getStaffing(@PathVariable Long positionId) {
        return ApiResponse.success(positionStaffingService.getByPositionId(positionId));
    }
    
    @PutMapping("/{positionId}/staffing")
    @Operation(summary = "设置岗位编制", description = "设置岗位各班次编制")
    public ApiResponse<Void> setStaffing(@PathVariable Long positionId, @Valid @RequestBody PositionStaffingRequest request) {
        request.setPositionId(positionId);
        positionStaffingService.setStaffing(request);
        return ApiResponse.success();
    }
    
    @DeleteMapping("/staffing/{id}")
    @Operation(summary = "删除编制配置", description = "删除岗位编制配置")
    public ApiResponse<Void> deleteStaffing(@PathVariable Long id) {
        positionStaffingService.delete(id);
        return ApiResponse.success();
    }
}

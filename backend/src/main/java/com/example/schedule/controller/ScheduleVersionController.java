
package com.example.schedule.controller;

import com.example.schedule.common.ApiResponse;
import com.example.schedule.dto.request.ScheduleCopyRequest;
import com.example.schedule.dto.response.ScheduleVersionResponse;
import com.example.schedule.service.AuthService;
import com.example.schedule.service.ScheduleVersionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/schedule-versions")
@RequiredArgsConstructor
@Tag(name = "排班版本", description = "排班版本管理")
public class ScheduleVersionController {
    
    private final ScheduleVersionService scheduleVersionService;
    private final AuthService authService;
    
    @GetMapping
    @Operation(summary = "获取版本列表", description = "获取排班版本列表")
    public ApiResponse<List<ScheduleVersionResponse>> getVersions(
            @RequestParam(required = false) Long orgId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusMonths(1);
        if (endDate == null) endDate = LocalDate.now().plusMonths(1);
        return ApiResponse.success(scheduleVersionService.getVersions(orgId, startDate, endDate));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取版本详情", description = "根据ID获取排班版本")
    public ApiResponse<ScheduleVersionResponse> getById(@PathVariable Long id) {
        return ApiResponse.success(scheduleVersionService.getById(id));
    }
    
    @PostMapping("/{id}/publish")
    @Operation(summary = "发布排班", description = "发布排班版本")
    public ApiResponse<ScheduleVersionResponse> publish(@PathVariable Long id) {
        Long userId = authService.getCurrentUserEntity().getId();
        return ApiResponse.success(scheduleVersionService.publish(id, userId));
    }
    
    @PostMapping("/{id}/revoke")
    @Operation(summary = "撤回排班", description = "撤回已发布的排班")
    public ApiResponse<ScheduleVersionResponse> revoke(@PathVariable Long id) {
        return ApiResponse.success(scheduleVersionService.revoke(id));
    }
    
    @PostMapping("/{id}/copy")
    @Operation(summary = "复制排班", description = "复制到其他周期")
    public ApiResponse<ScheduleVersionResponse> copy(@PathVariable Long id, @Valid @RequestBody ScheduleCopyRequest request) {
        Long userId = authService.getCurrentUserEntity().getId();
        return ApiResponse.success(scheduleVersionService.copy(id, request, userId));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除排班", description = "删除排班版本")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        scheduleVersionService.delete(id);
        return ApiResponse.success();
    }
}

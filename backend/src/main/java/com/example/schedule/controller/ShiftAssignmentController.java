package com.example.schedule.controller;

import com.example.schedule.common.ApiResponse;
import com.example.schedule.dto.request.BatchShiftAssignmentRequest;
import com.example.schedule.dto.request.ShiftAssignmentRequest;
import com.example.schedule.dto.response.ShiftAssignmentResponse;
import com.example.schedule.entity.ScheduleAssignment;
import com.example.schedule.entity.User;
import com.example.schedule.service.AuthService;
import com.example.schedule.service.ShiftAssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/assignments")
@RequiredArgsConstructor
@Tag(name = "排班分配", description = "手动排班分配管理")
public class ShiftAssignmentController {

    private final ShiftAssignmentService shiftAssignmentService;
    private final AuthService authService;

    @GetMapping("/version/{versionId}")
    @Operation(summary = "获取版本排班", description = "根据版本ID获取所有排班分配")
    public ApiResponse<List<ShiftAssignmentResponse>> getByVersion(@PathVariable Long versionId) {
        return ApiResponse.success(shiftAssignmentService.getByVersionId(versionId));
    }

    @GetMapping("/version/{versionId}/range")
    @Operation(summary = "获取版本排班(日期范围)", description = "根据版本ID和日期范围获取排班分配")
    public ApiResponse<List<ShiftAssignmentResponse>> getByVersionAndRange(
            @PathVariable Long versionId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ApiResponse.success(shiftAssignmentService.getByVersionIdAndDateRange(versionId, startDate, endDate));
    }

    @GetMapping("/my")
    @Operation(summary = "获取我的排班", description = "员工查看自己的排班")
    public ApiResponse<List<ShiftAssignmentResponse>> getMyAssignments(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        User user = authService.getCurrentUserEntity();
        log.info("获取我的排班: userId={}, username={}, employeeId={}, startDate={}, endDate={}",
                user.getId(), user.getUsername(), user.getEmployeeId(), startDate, endDate);
        if (user.getEmployeeId() == null) {
            log.warn("当前用户未关联员工: userId={}, username={}", user.getId(), user.getUsername());
            return ApiResponse.success(List.of());
        }
        if (startDate != null && endDate != null) {
            List<ShiftAssignmentResponse> result = shiftAssignmentService.getByEmployeeIdAndDateRange(user.getEmployeeId(), startDate, endDate);
            log.info("查询结果: employeeId={}, count={}", user.getEmployeeId(), result.size());
            return ApiResponse.success(result);
        }
        List<ShiftAssignmentResponse> result = shiftAssignmentService.getByEmployeeId(user.getEmployeeId());
        log.info("查询结果(全部): employeeId={}, count={}", user.getEmployeeId(), result.size());
        return ApiResponse.success(result);
    }

    @PostMapping
    @Operation(summary = "创建排班分配", description = "给员工分配班次，如已存在则更新")
    public ApiResponse<ShiftAssignmentResponse> create(@Valid @RequestBody ShiftAssignmentRequest request) {
        log.info("创建排班分配: versionId={}, employeeId={}, positionId={}, shiftId={}, workDate={}",
                request.getVersionId(), request.getEmployeeId(), request.getPositionId(), request.getShiftId(), request.getWorkDate());
        return ApiResponse.success(shiftAssignmentService.create(request));
    }

    @PostMapping("/batch")
    @Operation(summary = "批量创建排班分配", description = "批量给员工分配班次")
    public ApiResponse<List<ShiftAssignmentResponse>> batchCreate(@Valid @RequestBody BatchShiftAssignmentRequest request) {
        return ApiResponse.success(shiftAssignmentService.batchCreate(request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除排班分配", description = "删除单个排班分配")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        shiftAssignmentService.delete(id);
        return ApiResponse.success();
    }
}

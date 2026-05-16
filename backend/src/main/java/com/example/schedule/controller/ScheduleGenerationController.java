
package com.example.schedule.controller;

import com.example.schedule.common.ApiResponse;
import com.example.schedule.dto.request.ScheduleGenerationRequest;
import com.example.schedule.dto.response.ScheduleGenerationJobResponse;
import com.example.schedule.service.AuthService;
import com.example.schedule.service.ScheduleGenerationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/schedules")
@RequiredArgsConstructor
@Tag(name = "排班生成", description = "AI排班生成")
public class ScheduleGenerationController {
    
    private final ScheduleGenerationService scheduleGenerationService;
    private final AuthService authService;
    
    @PostMapping("/generate")
    @Operation(summary = "提交排班生成任务", description = "异步生成排班，返回jobId")
    public ApiResponse<ScheduleGenerationJobResponse> generate(@Valid @RequestBody ScheduleGenerationRequest request) {
        Long userId = authService.getCurrentUserEntity().getId();
        return ApiResponse.success(scheduleGenerationService.submitJob(request, userId));
    }
    
    @GetMapping("/jobs/{jobId}")
    @Operation(summary = "查询生成进度", description = "根据jobId查询生成进度/结果")
    public ApiResponse<ScheduleGenerationJobResponse> getJobStatus(@PathVariable String jobId) {
        return ApiResponse.success(scheduleGenerationService.getJobStatus(jobId));
    }
    
    @DeleteMapping("/jobs/{jobId}")
    @Operation(summary = "取消生成任务", description = "取消正在运行的生成任务")
    public ApiResponse<Void> cancelJob(@PathVariable String jobId) {
        scheduleGenerationService.cancelJob(jobId);
        return ApiResponse.success();
    }
}

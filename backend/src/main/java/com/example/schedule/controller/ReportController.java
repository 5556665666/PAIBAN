
package com.example.schedule.controller;

import com.example.schedule.common.ApiResponse;
import com.example.schedule.dto.request.ReportExportRequest;
import com.example.schedule.dto.response.AttendanceReportResponse;
import com.example.schedule.dto.response.UtilizationReportResponse;
import com.example.schedule.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@Tag(name = "统计报表", description = "出勤统计、利用率报表")
public class ReportController {
    
    private final ReportService reportService;
    
    @GetMapping("/attendance")
    @Operation(summary = "出勤统计", description = "获取出勤统计报表")
    public ApiResponse<AttendanceReportResponse> getAttendanceReport(
            @RequestParam(required = false) Long orgId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        return ApiResponse.success(reportService.getAttendanceReport(orgId, startDate, endDate));
    }
    
    @GetMapping("/utilization")
    @Operation(summary = "人力利用率", description = "获取人力利用率报表")
    public ApiResponse<UtilizationReportResponse> getUtilizationReport(
            @RequestParam(required = false) Long orgId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        return ApiResponse.success(reportService.getUtilizationReport(orgId, startDate, endDate));
    }
    
    @PostMapping("/export")
    @Operation(summary = "创建导出任务", description = "创建异步导出任务")
    public ApiResponse<Map<String, String>> createExportJob(@RequestBody ReportExportRequest request) {
        String jobId = reportService.createExportJob(request);
        Map<String, String> result = new HashMap<>();
        result.put("exportJobId", jobId);
        return ApiResponse.success(result);
    }
    
    @GetMapping("/export/{jobId}")
    @Operation(summary = "查询导出状态", description = "获取下载链接/状态")
    public ApiResponse<Map<String, String>> getExportStatus(@PathVariable String jobId) {
        String downloadUrl = reportService.getExportDownloadUrl(jobId);
        Map<String, String> result = new HashMap<>();
        result.put("status", "COMPLETED");
        result.put("downloadUrl", downloadUrl);
        return ApiResponse.success(result);
    }
}

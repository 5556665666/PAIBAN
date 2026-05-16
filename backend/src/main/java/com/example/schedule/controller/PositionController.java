
package com.example.schedule.controller;

import com.example.schedule.common.ApiResponse;
import com.example.schedule.dto.request.PositionCreateRequest;
import com.example.schedule.dto.response.PositionResponse;
import com.example.schedule.service.PositionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/positions")
@RequiredArgsConstructor
@Tag(name = "岗位管理", description = "岗位CRUD")
public class PositionController {
    
    private final PositionService positionService;
    
    @GetMapping
    @Operation(summary = "获取岗位列表", description = "获取所有岗位")
    public ApiResponse<List<PositionResponse>> getAll() {
        return ApiResponse.success(positionService.getAll());
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取岗位详情", description = "根据ID获取岗位")
    public ApiResponse<PositionResponse> getById(@PathVariable Long id) {
        return ApiResponse.success(positionService.getById(id));
    }
    
    @GetMapping("/department/{departmentId}")
    @Operation(summary = "按部门获取岗位", description = "根据部门ID获取岗位列表")
    public ApiResponse<List<PositionResponse>> getByDepartmentId(@PathVariable Long departmentId) {
        return ApiResponse.success(positionService.getByDepartmentId(departmentId));
    }
    
    @PostMapping
    @Operation(summary = "创建岗位", description = "创建新的岗位")
    public ApiResponse<PositionResponse> create(@Valid @RequestBody PositionCreateRequest request) {
        return ApiResponse.success(positionService.create(request));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "更新岗位", description = "更新岗位信息")
    public ApiResponse<PositionResponse> update(@PathVariable Long id, @Valid @RequestBody PositionCreateRequest request) {
        return ApiResponse.success(positionService.update(id, request));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除岗位", description = "停用岗位")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        positionService.delete(id);
        return ApiResponse.success();
    }
}

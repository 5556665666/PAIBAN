
package com.example.schedule.controller;

import com.example.schedule.common.ApiResponse;
import com.example.schedule.dto.request.DepartmentCreateRequest;
import com.example.schedule.dto.response.DepartmentResponse;
import com.example.schedule.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/departments")
@RequiredArgsConstructor
@Tag(name = "部门管理", description = "部门CRUD")
public class DepartmentController {
    
    private final DepartmentService departmentService;
    
    @GetMapping
    @Operation(summary = "获取部门列表", description = "获取所有部门")
    public ApiResponse<List<DepartmentResponse>> getAll() {
        return ApiResponse.success(departmentService.getAll());
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取部门详情", description = "根据ID获取部门")
    public ApiResponse<DepartmentResponse> getById(@PathVariable Long id) {
        return ApiResponse.success(departmentService.getById(id));
    }
    
    @GetMapping("/org/{orgId}")
    @Operation(summary = "按组织获取部门", description = "根据组织ID获取部门列表")
    public ApiResponse<List<DepartmentResponse>> getByOrgId(@PathVariable Long orgId) {
        return ApiResponse.success(departmentService.getByOrgId(orgId));
    }
    
    @PostMapping
    @Operation(summary = "创建部门", description = "创建新的部门")
    public ApiResponse<DepartmentResponse> create(@Valid @RequestBody DepartmentCreateRequest request) {
        return ApiResponse.success(departmentService.create(request));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "更新部门", description = "更新部门信息")
    public ApiResponse<DepartmentResponse> update(@PathVariable Long id, @Valid @RequestBody DepartmentCreateRequest request) {
        return ApiResponse.success(departmentService.update(id, request));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除部门", description = "停用部门")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        departmentService.delete(id);
        return ApiResponse.success();
    }
}

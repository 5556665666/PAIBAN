
package com.example.schedule.controller;

import com.example.schedule.common.ApiResponse;
import com.example.schedule.common.PageResponse;
import com.example.schedule.dto.request.EmployeeCreateRequest;
import com.example.schedule.dto.request.EmployeeImportRequest;
import com.example.schedule.dto.request.EmployeeUpdateRequest;
import com.example.schedule.dto.response.EmployeeImportResultResponse;
import com.example.schedule.dto.response.EmployeeResponse;
import com.example.schedule.entity.User;
import com.example.schedule.service.AuthService;
import com.example.schedule.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
@Tag(name = "员工管理", description = "员工档案CRUD")
public class EmployeeController {
    
    private final EmployeeService employeeService;
    private final AuthService authService;
    
    @GetMapping
    @Operation(summary = "获取员工列表", description = "分页获取员工列表")
    public ApiResponse<PageResponse<EmployeeResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        Page<EmployeeResponse> employeePage = employeeService.getAll(page, pageSize);
        return ApiResponse.success(PageResponse.of(
                employeePage.getContent(),
                employeePage.getNumber(),
                employeePage.getSize(),
                employeePage.getTotalElements()
        ));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取员工详情", description = "根据ID获取员工")
    public ApiResponse<EmployeeResponse> getById(@PathVariable Long id) {
        return ApiResponse.success(employeeService.getById(id));
    }
    
    @GetMapping("/me")
    @Operation(summary = "获取当前员工信息", description = "员工查看本人信息")
    public ApiResponse<EmployeeResponse> getCurrentEmployee() {
        User user = authService.getCurrentUserEntity();
        if (user.getEmployeeId() == null) {
            throw new com.example.schedule.exception.BusinessException(
                    com.example.schedule.common.ErrorCode.FORBIDDEN, "当前用户未关联员工");
        }
        return ApiResponse.success(employeeService.getById(user.getEmployeeId()));
    }
    
    @GetMapping("/status/{status}")
    @Operation(summary = "按状态获取员工", description = "根据状态获取员工列表")
    public ApiResponse<List<EmployeeResponse>> getByStatus(@PathVariable String status) {
        return ApiResponse.success(employeeService.getByStatus(status));
    }
    
    @PostMapping
    @Operation(summary = "创建员工", description = "创建新的员工")
    public ApiResponse<EmployeeResponse> create(@Valid @RequestBody EmployeeCreateRequest request) {
        return ApiResponse.success(employeeService.create(request));
    }
    
    @PatchMapping("/{id}")
    @Operation(summary = "更新员工", description = "更新员工信息")
    public ApiResponse<EmployeeResponse> update(@PathVariable Long id, @RequestBody EmployeeUpdateRequest request) {
        return ApiResponse.success(employeeService.update(id, request));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除员工", description = "停用员工")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        employeeService.delete(id);
        return ApiResponse.success();
    }
    
    @PostMapping("/import")
    @Operation(summary = "批量导入员工", description = "通过CSV批量导入员工")
    public ApiResponse<EmployeeImportResultResponse> importEmployees(@RequestBody EmployeeImportRequest request) {
        return ApiResponse.success(employeeService.importEmployees(request));
    }
}

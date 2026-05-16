
package com.example.schedule.controller;

import com.example.schedule.common.ApiResponse;
import com.example.schedule.dto.request.OrganizationUnitCreateRequest;
import com.example.schedule.dto.request.OrganizationUnitUpdateRequest;
import com.example.schedule.dto.response.OrganizationUnitResponse;
import com.example.schedule.service.OrganizationUnitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/organizations")
@RequiredArgsConstructor
@Tag(name = "组织单元管理", description = "组织单元CRUD")
public class OrganizationUnitController {
    
    private final OrganizationUnitService organizationUnitService;
    
    @GetMapping
    @Operation(summary = "获取组织单元列表", description = "获取所有组织单元")
    public ApiResponse<List<OrganizationUnitResponse>> getAll() {
        return ApiResponse.success(organizationUnitService.getAll());
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取组织单元详情", description = "根据ID获取组织单元")
    public ApiResponse<OrganizationUnitResponse> getById(@PathVariable Long id) {
        return ApiResponse.success(organizationUnitService.getById(id));
    }
    
    @PostMapping
    @Operation(summary = "创建组织单元", description = "创建新的组织单元")
    public ApiResponse<OrganizationUnitResponse> create(@Valid @RequestBody OrganizationUnitCreateRequest request) {
        return ApiResponse.success(organizationUnitService.create(request));
    }
    
    @PatchMapping("/{id}")
    @Operation(summary = "更新组织单元", description = "更新组织单元信息")
    public ApiResponse<OrganizationUnitResponse> update(@PathVariable Long id, @RequestBody OrganizationUnitUpdateRequest request) {
        return ApiResponse.success(organizationUnitService.update(id, request));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除组织单元", description = "删除组织单元")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        organizationUnitService.delete(id);
        return ApiResponse.success();
    }
}


package com.example.schedule.controller;

import com.example.schedule.common.ApiResponse;
import com.example.schedule.dto.request.ShiftTemplateCreateRequest;
import com.example.schedule.dto.response.ShiftTemplateResponse;
import com.example.schedule.service.ShiftTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/shift-templates")
@RequiredArgsConstructor
@Tag(name = "班次管理", description = "班次模板CRUD")
public class ShiftTemplateController {
    
    private final ShiftTemplateService shiftTemplateService;
    
    @GetMapping
    @Operation(summary = "获取班次列表", description = "获取所有班次模板")
    public ApiResponse<List<ShiftTemplateResponse>> getAll() {
        return ApiResponse.success(shiftTemplateService.getAll());
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取班次详情", description = "根据ID获取班次模板")
    public ApiResponse<ShiftTemplateResponse> getById(@PathVariable Long id) {
        return ApiResponse.success(shiftTemplateService.getById(id));
    }
    
    @PostMapping
    @Operation(summary = "创建班次", description = "创建新的班次模板")
    public ApiResponse<ShiftTemplateResponse> create(@Valid @RequestBody ShiftTemplateCreateRequest request) {
        return ApiResponse.success(shiftTemplateService.create(request));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "更新班次", description = "更新班次模板信息")
    public ApiResponse<ShiftTemplateResponse> update(@PathVariable Long id, @Valid @RequestBody ShiftTemplateCreateRequest request) {
        return ApiResponse.success(shiftTemplateService.update(id, request));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除班次", description = "删除班次模板")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        shiftTemplateService.delete(id);
        return ApiResponse.success();
    }
}

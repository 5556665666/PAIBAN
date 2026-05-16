
package com.example.schedule.controller;

import com.example.schedule.common.ApiResponse;
import com.example.schedule.common.PageResponse;
import com.example.schedule.dto.request.LeaveRequestApproveRequest;
import com.example.schedule.dto.request.LeaveRequestCreateRequest;
import com.example.schedule.dto.response.LeaveRequestResponse;
import com.example.schedule.entity.Role;
import com.example.schedule.entity.User;
import com.example.schedule.service.AuthService;
import com.example.schedule.service.LeaveRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/requests")
@RequiredArgsConstructor
@Tag(name = "请假申请", description = "请假与调班申请")
public class LeaveRequestController {
    
    private final LeaveRequestService leaveRequestService;
    private final AuthService authService;
    
    @GetMapping
    @Operation(summary = "获取申请列表", description = "员工看本人；管理员看待办/历史")
    public ApiResponse<PageResponse<LeaveRequestResponse>> getAll(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        
        User user = authService.getCurrentUserEntity();
        
        if (user.getRole() == Role.EMPLOYEE && user.getEmployeeId() != null) {
            List<LeaveRequestResponse> requests = leaveRequestService.getByEmployeeId(user.getEmployeeId());
            return ApiResponse.success(PageResponse.of(requests, 0, requests.size(), requests.size()));
        }
        
        Page<LeaveRequestResponse> requestPage = leaveRequestService.getAll(status, page, pageSize);
        return ApiResponse.success(PageResponse.of(
                requestPage.getContent(),
                requestPage.getNumber(),
                requestPage.getSize(),
                requestPage.getTotalElements()
        ));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取申请详情", description = "根据ID获取申请")
    public ApiResponse<LeaveRequestResponse> getById(@PathVariable Long id) {
        User user = authService.getCurrentUserEntity();
        LeaveRequestResponse request = leaveRequestService.getById(id);
        
        if (user.getRole() == Role.EMPLOYEE && !request.getEmployeeId().equals(user.getEmployeeId())) {
            throw new com.example.schedule.exception.BusinessException(
                    com.example.schedule.common.ErrorCode.FORBIDDEN, "无权查看他人申请");
        }
        
        return ApiResponse.success(request);
    }
    
    @PostMapping
    @Operation(summary = "提交申请", description = "员工提交请假/调班申请")
    public ApiResponse<LeaveRequestResponse> create(@Valid @RequestBody LeaveRequestCreateRequest request) {
        User user = authService.getCurrentUserEntity();
        
        if (user.getRole() == Role.EMPLOYEE && user.getEmployeeId() == null) {
            throw new com.example.schedule.exception.BusinessException(
                    com.example.schedule.common.ErrorCode.FORBIDDEN, "当前用户未关联员工");
        }
        
        Long employeeId = user.getRole() == Role.ADMIN && request.getType().equals("LEAVE")
                ? request.getType().hashCode() : user.getEmployeeId();
        
        if (user.getRole() == Role.EMPLOYEE) {
            employeeId = user.getEmployeeId();
        }
        
        return ApiResponse.success(leaveRequestService.create(request, employeeId));
    }
    
    @PostMapping("/{id}/approve")
    @Operation(summary = "审批通过", description = "管理员审批通过申请")
    public ApiResponse<LeaveRequestResponse> approve(@PathVariable Long id, @RequestBody LeaveRequestApproveRequest request) {
        Long approverId = authService.getCurrentUserEntity().getId();
        return ApiResponse.success(leaveRequestService.approve(id, request, approverId));
    }
    
    @PostMapping("/{id}/reject")
    @Operation(summary = "驳回申请", description = "管理员驳回申请")
    public ApiResponse<LeaveRequestResponse> reject(@PathVariable Long id, @RequestBody LeaveRequestApproveRequest request) {
        Long approverId = authService.getCurrentUserEntity().getId();
        return ApiResponse.success(leaveRequestService.reject(id, request, approverId));
    }
}

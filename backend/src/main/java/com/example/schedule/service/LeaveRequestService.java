
package com.example.schedule.service;

import com.example.schedule.dto.request.LeaveRequestApproveRequest;
import com.example.schedule.dto.request.LeaveRequestCreateRequest;
import com.example.schedule.dto.response.LeaveRequestResponse;
import com.example.schedule.entity.Employee;
import com.example.schedule.entity.LeaveRequest;
import com.example.schedule.entity.User;
import com.example.schedule.exception.BusinessException;
import com.example.schedule.exception.ResourceNotFoundException;
import com.example.schedule.repository.EmployeeRepository;
import com.example.schedule.repository.LeaveRequestRepository;
import com.example.schedule.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeaveRequestService {
    
    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    
    public Page<LeaveRequestResponse> getAll(String status, int page, int pageSize) {
        Pageable pageable = PageRequest.of(page, pageSize);
        Page<LeaveRequest> requestPage;
        
        if (status != null && !status.isEmpty()) {
            LeaveRequest.Status statusEnum = LeaveRequest.Status.valueOf(status.toUpperCase());
            requestPage = leaveRequestRepository.findByStatus(statusEnum, pageable);
        } else {
            requestPage = leaveRequestRepository.findAll(pageable);
        }
        
        return requestPage.map(this::toResponse);
    }
    
    public List<LeaveRequestResponse> getByEmployeeId(Long employeeId) {
        return leaveRequestRepository.findByEmployeeId(employeeId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public LeaveRequestResponse getById(Long id) {
        LeaveRequest request = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("请假申请", id));
        return toResponse(request);
    }
    
    @Transactional
    public LeaveRequestResponse create(LeaveRequestCreateRequest request, Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("员工", employeeId));
        
        String requestNo = generateRequestNo();
        
        LeaveRequest leaveRequest = LeaveRequest.builder()
                .requestNo(requestNo)
                .employeeId(employeeId)
                .type(LeaveRequest.RequestType.valueOf(request.getType().toUpperCase()))
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .reason(request.getReason())
                .status(LeaveRequest.Status.PENDING)
                .build();
        
        LeaveRequest saved = leaveRequestRepository.save(leaveRequest);
        log.info("创建请假申请: {}", saved.getId());
        return toResponse(saved);
    }
    
    @Transactional
    public LeaveRequestResponse approve(Long id, LeaveRequestApproveRequest request, Long approverId) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("请假申请", id));
        
        if (leaveRequest.getStatus() != LeaveRequest.Status.PENDING) {
            throw new BusinessException(com.example.schedule.common.ErrorCode.CONFLICT_REVISION, "申请状态不是待审批");
        }
        
        leaveRequest.setStatus(LeaveRequest.Status.APPROVED);
        leaveRequest.setApproveComment(request.getComment());
        leaveRequest.setApprovedBy(approverId);
        leaveRequest.setApprovedAt(LocalDateTime.now());
        
        LeaveRequest updated = leaveRequestRepository.save(leaveRequest);
        log.info("审批通过请假申请: {}", id);
        return toResponse(updated);
    }
    
    @Transactional
    public LeaveRequestResponse reject(Long id, LeaveRequestApproveRequest request, Long approverId) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("请假申请", id));
        
        if (leaveRequest.getStatus() != LeaveRequest.Status.PENDING) {
            throw new BusinessException(com.example.schedule.common.ErrorCode.CONFLICT_REVISION, "申请状态不是待审批");
        }
        
        leaveRequest.setStatus(LeaveRequest.Status.REJECTED);
        leaveRequest.setApproveComment(request.getComment());
        leaveRequest.setApprovedBy(approverId);
        leaveRequest.setApprovedAt(LocalDateTime.now());
        
        LeaveRequest updated = leaveRequestRepository.save(leaveRequest);
        log.info("驳回请假申请: {}", id);
        return toResponse(updated);
    }
    
    private String generateRequestNo() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = String.format("%04d", (int) (Math.random() * 10000));
        return "LR" + timestamp.substring(timestamp.length() - 8) + random;
    }
    
    private LeaveRequestResponse toResponse(LeaveRequest request) {
        Employee employee = employeeRepository.findById(request.getEmployeeId()).orElse(null);
        User approver = request.getApprovedBy() != null 
                ? userRepository.findById(request.getApprovedBy()).orElse(null)
                : null;
        
        return LeaveRequestResponse.builder()
                .id(request.getId())
                .requestNo(request.getRequestNo())
                .employeeId(request.getEmployeeId())
                .employeeName(employee != null ? employee.getName() : null)
                .employeeNo(employee != null ? employee.getEmployeeNo() : null)
                .type(request.getType().name())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .reason(request.getReason())
                .status(request.getStatus().name())
                .approveComment(request.getApproveComment())
                .approvedBy(request.getApprovedBy())
                .approvedByName(approver != null ? approver.getUsername() : null)
                .approvedAt(request.getApprovedAt())
                .createdAt(request.getCreatedAt())
                .updatedAt(request.getUpdatedAt())
                .build();
    }
}

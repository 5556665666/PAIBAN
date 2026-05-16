
package com.example.schedule.service;

import com.example.schedule.dto.request.ScheduleCopyRequest;
import com.example.schedule.dto.response.ScheduleVersionResponse;
import com.example.schedule.entity.OrganizationUnit;
import com.example.schedule.entity.ScheduleAssignment;
import com.example.schedule.entity.ScheduleVersion;
import com.example.schedule.entity.User;
import com.example.schedule.exception.BusinessException;
import com.example.schedule.exception.ResourceNotFoundException;
import com.example.schedule.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleVersionService {
    
    private final ScheduleVersionRepository versionRepository;
    private final ScheduleAssignmentRepository assignmentRepository;
    private final OrganizationUnitRepository organizationUnitRepository;
    private final UserRepository userRepository;
    
    public List<ScheduleVersionResponse> getVersions(Long orgId, LocalDate startDate, LocalDate endDate) {
        if (orgId != null) {
            return versionRepository.findByOrgIdAndStartDateBetween(orgId, startDate, endDate).stream()
                    .map(this::toResponse)
                    .collect(Collectors.toList());
        }
        return versionRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public ScheduleVersionResponse getById(Long id) {
        ScheduleVersion version = versionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("排班版本", id));
        return toResponse(version);
    }
    
    @Transactional
    public ScheduleVersionResponse publish(Long id, Long userId) {
        ScheduleVersion version = versionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("排班版本", id));
        
        if (version.getStatus() == ScheduleVersion.Status.PUBLISHED) {
            throw new BusinessException(com.example.schedule.common.ErrorCode.SCHEDULE_PUBLISHED_IMMUTABLE, "已发布的排班不可重复发布");
        }
        
        version.setStatus(ScheduleVersion.Status.PUBLISHED);
        version.setPublishedAt(LocalDateTime.now());
        
        ScheduleVersion updated = versionRepository.save(version);
        log.info("发布排班版本: {}", id);
        return toResponse(updated);
    }
    
    @Transactional
    public ScheduleVersionResponse revoke(Long id) {
        ScheduleVersion version = versionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("排班版本", id));
        
        if (version.getStatus() != ScheduleVersion.Status.PUBLISHED) {
            throw new BusinessException(com.example.schedule.common.ErrorCode.CONFLICT_REVISION, "只能撤回已发布的排班");
        }
        
        version.setStatus(ScheduleVersion.Status.DRAFT);
        version.setPublishedAt(null);
        
        ScheduleVersion updated = versionRepository.save(version);
        log.info("撤回排班版本: {}", id);
        return toResponse(updated);
    }
    
    @Transactional
    public ScheduleVersionResponse copy(Long id, ScheduleCopyRequest request, Long userId) {
        ScheduleVersion sourceVersion = versionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("排班版本", id));
        
        Integer versionNumber = versionRepository.findMaxVersionNumber(
                sourceVersion.getOrgId(), request.getTargetStartDate(), request.getTargetEndDate());
        versionNumber = versionNumber != null ? versionNumber + 1 : 1;
        
        ScheduleVersion newVersion = ScheduleVersion.builder()
                .orgId(sourceVersion.getOrgId())
                .startDate(request.getTargetStartDate())
                .endDate(request.getTargetEndDate())
                .versionNumber(versionNumber)
                .status(ScheduleVersion.Status.DRAFT)
                .sourceVersionId(id)
                .createdBy(userId)
                .build();
        
        newVersion = versionRepository.save(newVersion);
        
        List<ScheduleAssignment> sourceAssignments = assignmentRepository.findByVersionId(id);
        LocalDate sourceStart = sourceVersion.getStartDate();
        LocalDate targetStart = request.getTargetStartDate();
        final long daysOffset = java.time.temporal.ChronoUnit.DAYS.between(sourceStart, targetStart);
        final Long newVersionId = newVersion.getId();
        
        List<ScheduleAssignment> newAssignments = sourceAssignments.stream()
                .map(assignment -> ScheduleAssignment.builder()
                        .versionId(newVersionId)
                        .employeeId(assignment.getEmployeeId())
                        .positionId(assignment.getPositionId())
                        .shiftId(assignment.getShiftId())
                        .workDate(assignment.getWorkDate().plusDays(daysOffset))
                        .status(ScheduleAssignment.Status.ASSIGNED)
                        .build())
                .collect(Collectors.toList());
        
        assignmentRepository.saveAll(newAssignments);
        
        log.info("复制排班版本: sourceId={}, newId={}", id, newVersion.getId());
        return toResponse(newVersion);
    }
    
    @Transactional
    public void delete(Long id) {
        ScheduleVersion version = versionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("排班版本", id));
        
        if (version.getStatus() == ScheduleVersion.Status.PUBLISHED) {
            throw new BusinessException(com.example.schedule.common.ErrorCode.SCHEDULE_PUBLISHED_IMMUTABLE, "已发布的排班不可删除");
        }
        
        assignmentRepository.deleteByVersionId(id);
        versionRepository.delete(version);
        log.info("删除排班版本: {}", id);
    }
    
    private ScheduleVersionResponse toResponse(ScheduleVersion version) {
        String orgName = organizationUnitRepository.findById(version.getOrgId())
                .map(OrganizationUnit::getName)
                .orElse(null);
        
        String createdByName = userRepository.findById(version.getCreatedBy())
                .map(User::getUsername)
                .orElse(null);
        
        return ScheduleVersionResponse.builder()
                .id(version.getId())
                .jobId(version.getJobId())
                .orgId(version.getOrgId())
                .orgName(orgName)
                .startDate(version.getStartDate())
                .endDate(version.getEndDate())
                .versionNumber(version.getVersionNumber())
                .status(version.getStatus().name())
                .generatedAt(version.getGeneratedAt())
                .publishedAt(version.getPublishedAt())
                .sourceVersionId(version.getSourceVersionId())
                .createdBy(version.getCreatedBy())
                .createdByName(createdByName)
                .createdAt(version.getCreatedAt())
                .updatedAt(version.getUpdatedAt())
                .build();
    }
}

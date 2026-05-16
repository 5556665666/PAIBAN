package com.example.schedule.service;

import com.example.schedule.dto.request.BatchShiftAssignmentRequest;
import com.example.schedule.dto.request.ShiftAssignmentRequest;
import com.example.schedule.dto.response.ShiftAssignmentResponse;
import com.example.schedule.entity.*;
import com.example.schedule.exception.BusinessException;
import com.example.schedule.exception.ResourceNotFoundException;
import com.example.schedule.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShiftAssignmentService {

    private final ScheduleAssignmentRepository assignmentRepository;
    private final ScheduleVersionRepository versionRepository;
    private final EmployeeRepository employeeRepository;
    private final PositionRepository positionRepository;
    private final ShiftTemplateRepository shiftTemplateRepository;

    public List<ShiftAssignmentResponse> getByVersionId(Long versionId) {
        return assignmentRepository.findByVersionId(versionId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<ShiftAssignmentResponse> getByVersionIdAndDateRange(Long versionId, LocalDate startDate, LocalDate endDate) {
        return assignmentRepository.findByVersionIdAndWorkDateBetween(versionId, startDate, endDate).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<ShiftAssignmentResponse> getByEmployeeId(Long employeeId) {
        return assignmentRepository.findByEmployeeId(employeeId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<ShiftAssignmentResponse> getByEmployeeIdAndDateRange(Long employeeId, LocalDate startDate, LocalDate endDate) {
        List<ScheduleVersion> publishedVersions = versionRepository.findVersionsCoveringDateRange(
                startDate, endDate, List.of(ScheduleVersion.Status.PUBLISHED));
        log.info("查找已发布版本: startDate={}, endDate={}, count={}", startDate, endDate, publishedVersions.size());

        if (!publishedVersions.isEmpty()) {
            List<Long> versionIds = publishedVersions.stream().map(ScheduleVersion::getId).collect(Collectors.toList());
            List<ScheduleAssignment> assignments = assignmentRepository.findByEmployeeIdAndDateRangeAndVersionIds(employeeId, startDate, endDate, versionIds);
            log.info("已发布版本排班: employeeId={}, versionIds={}, count={}", employeeId, versionIds, assignments.size());
            return assignments.stream().map(this::toResponse).collect(Collectors.toList());
        }

        List<ScheduleVersion> draftVersions = versionRepository.findVersionsCoveringDateRange(
                startDate, endDate, List.of(ScheduleVersion.Status.DRAFT));
        log.info("查找草稿版本: startDate={}, endDate={}, count={}", startDate, endDate, draftVersions.size());

        if (!draftVersions.isEmpty()) {
            List<Long> versionIds = draftVersions.stream().map(ScheduleVersion::getId).collect(Collectors.toList());
            List<ScheduleAssignment> assignments = assignmentRepository.findByEmployeeIdAndDateRangeAndVersionIds(employeeId, startDate, endDate, versionIds);
            log.info("草稿版本排班: employeeId={}, versionIds={}, count={}", employeeId, versionIds, assignments.size());
            return assignments.stream().map(this::toResponse).collect(Collectors.toList());
        }

        log.info("未找到覆盖日期范围的排班版本: employeeId={}, startDate={}, endDate={}", employeeId, startDate, endDate);
        return List.of();
    }

    @Transactional
    public ShiftAssignmentResponse create(ShiftAssignmentRequest request) {
        validateVersionIsDraft(request.getVersionId());

        List<ScheduleAssignment> existingList = assignmentRepository
                .findByVersionIdAndEmployeeId(request.getVersionId(), request.getEmployeeId());
        List<ScheduleAssignment> sameDay = existingList.stream()
                .filter(a -> a.getWorkDate().equals(request.getWorkDate()) && a.getStatus() != ScheduleAssignment.Status.CANCELLED)
                .collect(Collectors.toList());

        if (!sameDay.isEmpty()) {
            assignmentRepository.deleteAll(sameDay);
            assignmentRepository.flush();
            log.info("删除旧排班: employeeId={}, date={}, count={}", request.getEmployeeId(), request.getWorkDate(), sameDay.size());
        }

        ScheduleAssignment assignment = ScheduleAssignment.builder()
                .versionId(request.getVersionId())
                .employeeId(request.getEmployeeId())
                .positionId(request.getPositionId())
                .shiftId(request.getShiftId())
                .workDate(request.getWorkDate())
                .status(ScheduleAssignment.Status.ASSIGNED)
                .build();
        ScheduleAssignment saved = assignmentRepository.save(assignment);
        log.info("创建排班分配: employeeId={}, date={}, shiftId={}", request.getEmployeeId(), request.getWorkDate(), request.getShiftId());
        return toResponse(saved);
    }

    @Transactional
    public List<ShiftAssignmentResponse> batchCreate(BatchShiftAssignmentRequest request) {
        validateVersionIsDraft(request.getVersionId());

        for (BatchShiftAssignmentRequest.AssignmentItem item : request.getAssignments()) {
            List<ScheduleAssignment> existingList = assignmentRepository
                    .findByVersionIdAndEmployeeId(request.getVersionId(), item.getEmployeeId());
            List<ScheduleAssignment> sameDay = existingList.stream()
                    .filter(a -> a.getWorkDate().equals(item.getWorkDate()) && a.getStatus() != ScheduleAssignment.Status.CANCELLED)
                    .collect(Collectors.toList());
            if (!sameDay.isEmpty()) {
                assignmentRepository.deleteAll(sameDay);
            }
        }
        assignmentRepository.flush();

        List<ScheduleAssignment> newAssignments = request.getAssignments().stream()
                .map(item -> ScheduleAssignment.builder()
                        .versionId(request.getVersionId())
                        .employeeId(item.getEmployeeId())
                        .positionId(item.getPositionId())
                        .shiftId(item.getShiftId())
                        .workDate(item.getWorkDate())
                        .status(ScheduleAssignment.Status.ASSIGNED)
                        .build())
                .collect(Collectors.toList());

        List<ScheduleAssignment> saved = assignmentRepository.saveAll(newAssignments);
        log.info("批量创建排班分配: versionId={}, count={}", request.getVersionId(), saved.size());
        return saved.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public void delete(Long id) {
        ScheduleAssignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("排班分配", id));
        validateVersionIsDraft(assignment.getVersionId());
        assignmentRepository.delete(assignment);
        log.info("删除排班分配: id={}", id);
    }

    @Transactional
    public void deleteByVersionIdAndEmployeeIdAndDate(Long versionId, Long employeeId, LocalDate workDate) {
        List<ScheduleAssignment> assignments = assignmentRepository.findByVersionIdAndEmployeeId(versionId, employeeId);
        List<ScheduleAssignment> toDelete = assignments.stream()
                .filter(a -> a.getWorkDate().equals(workDate))
                .collect(Collectors.toList());
        assignmentRepository.deleteAll(toDelete);
        log.info("删除排班分配: versionId={}, employeeId={}, date={}", versionId, employeeId, workDate);
    }

    private void validateVersionIsDraft(Long versionId) {
        ScheduleVersion version = versionRepository.findById(versionId)
                .orElseThrow(() -> new ResourceNotFoundException("排班版本", versionId));
        if (version.getStatus() == ScheduleVersion.Status.PUBLISHED) {
            throw new BusinessException(
                    com.example.schedule.common.ErrorCode.SCHEDULE_PUBLISHED_IMMUTABLE,
                    "已发布的排班版本不可修改，请先撤回");
        }
    }

    private ScheduleAssignment findExistingAssignment(Long versionId, Long employeeId, LocalDate workDate) {
        List<ScheduleAssignment> existing = assignmentRepository.findByVersionIdAndEmployeeId(versionId, employeeId);
        return existing.stream()
                .filter(a -> a.getWorkDate().equals(workDate) && a.getStatus() != ScheduleAssignment.Status.CANCELLED)
                .findFirst()
                .orElse(null);
    }

    private ShiftAssignmentResponse toResponse(ScheduleAssignment assignment) {
        String employeeName = null;
        String employeeNo = null;
        Long positionId = assignment.getPositionId();
        String positionName = null;

        Employee employee = employeeRepository.findById(assignment.getEmployeeId()).orElse(null);
        if (employee != null) {
            employeeName = employee.getName();
            employeeNo = employee.getEmployeeNo();
        }

        Position position = positionRepository.findById(positionId).orElse(null);
        if (position != null) {
            positionName = position.getName();
        }

        String shiftName = null;
        String shiftCode = null;
        String startTime = null;
        String endTime = null;
        Boolean isCrossDay = false;
        Boolean isNightShift = false;
        String color = null;

        ShiftTemplate shift = shiftTemplateRepository.findById(assignment.getShiftId()).orElse(null);
        if (shift != null) {
            shiftName = shift.getName();
            shiftCode = shift.getCode();
            startTime = shift.getStartTime() != null ? shift.getStartTime().toString() : null;
            endTime = shift.getEndTime() != null ? shift.getEndTime().toString() : null;
            isCrossDay = shift.getIsCrossDay();
            isNightShift = shift.getIsNightShift();
            color = shift.getColor();
        }

        return ShiftAssignmentResponse.builder()
                .id(assignment.getId())
                .versionId(assignment.getVersionId())
                .employeeId(assignment.getEmployeeId())
                .employeeName(employeeName)
                .employeeNo(employeeNo)
                .positionId(positionId)
                .positionName(positionName)
                .shiftId(assignment.getShiftId())
                .shiftName(shiftName)
                .shiftCode(shiftCode)
                .startTime(startTime)
                .endTime(endTime)
                .isCrossDay(isCrossDay)
                .isNightShift(isNightShift)
                .color(color)
                .workDate(assignment.getWorkDate())
                .status(assignment.getStatus().name())
                .build();
    }
}

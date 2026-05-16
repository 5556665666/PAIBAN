
package com.example.schedule.service;

import com.example.schedule.dto.request.ScheduleGenerationRequest;
import com.example.schedule.dto.response.ScheduleGenerationJobResponse;
import com.example.schedule.entity.*;
import com.example.schedule.exception.BusinessException;
import com.example.schedule.exception.ResourceNotFoundException;
import com.example.schedule.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScheduleGenerationService {
    
    private final ScheduleGenerationJobRepository jobRepository;
    private final ScheduleVersionRepository versionRepository;
    private final ScheduleAssignmentRepository assignmentRepository;
    private final OrganizationUnitRepository organizationUnitRepository;
    private final PositionRepository positionRepository;
    private final PositionStaffingRepository staffingRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeePositionRepository employeePositionRepository;
    private final EmployeeShiftTagRepository employeeShiftTagRepository;
    private final ShiftTemplateRepository shiftTemplateRepository;
    private final UserRepository userRepository;
    private final DeepSeekScheduleService deepSeekScheduleService;
    
    public ScheduleGenerationJobResponse submitJob(ScheduleGenerationRequest request, Long userId) {
        organizationUnitRepository.findById(request.getOrgId())
                .orElseThrow(() -> new ResourceNotFoundException("组织单元", request.getOrgId()));
        
        String jobId = UUID.randomUUID().toString();
        
        ScheduleGenerationJob job = ScheduleGenerationJob.builder()
                .id(jobId)
                .orgId(request.getOrgId())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(ScheduleGenerationJob.Status.PENDING)
                .progress(0)
                .createdBy(userId)
                .build();
        
        jobRepository.save(job);
        
        generateScheduleAsync(jobId, request);
        
        return toJobResponse(job);
    }
    
    public ScheduleGenerationJobResponse getJobStatus(String jobId) {
        ScheduleGenerationJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("生成任务", 0L));
        return toJobResponse(job);
    }
    
    @Async
    public void generateScheduleAsync(String jobId, ScheduleGenerationRequest request) {
        try {
            ScheduleGenerationJob job = jobRepository.findById(jobId).orElse(null);
            if (job == null) return;
            
            job.setStatus(ScheduleGenerationJob.Status.RUNNING);
            job.setProgress(10);
            jobRepository.save(job);
            
            Thread.sleep(1000);
            
            job.setProgress(30);
            jobRepository.save(job);
            
            List<Position> positions = positionRepository.findByStatus(Position.Status.ACTIVE);
            List<ShiftTemplate> shifts = shiftTemplateRepository.findAll();
            List<Employee> employees = employeeRepository.findByStatus(Employee.Status.ACTIVE);
            
            Map<Long, List<Long>> employeePositions = employeePositionRepository.findAll().stream()
                    .collect(Collectors.groupingBy(
                            ep -> ep.getId().getEmployeeId(),
                            Collectors.mapping(ep -> ep.getId().getPositionId(), Collectors.toList())
                    ));
            
            Map<Long, List<String>> employeeShiftTags = employeeShiftTagRepository.findAll().stream()
                    .collect(Collectors.groupingBy(
                            est -> est.getId().getEmployeeId(),
                            Collectors.mapping(est -> est.getId().getShiftTag(), Collectors.toList())
                    ));
            
            job.setProgress(50);
            jobRepository.save(job);
            
            Thread.sleep(1000);
            
            Integer versionNumber = versionRepository.findMaxVersionNumber(
                    request.getOrgId(), request.getStartDate(), request.getEndDate());
            versionNumber = versionNumber != null ? versionNumber + 1 : 1;
            
            ScheduleVersion version = ScheduleVersion.builder()
                    .jobId(jobId)
                    .orgId(request.getOrgId())
                    .startDate(request.getStartDate())
                    .endDate(request.getEndDate())
                    .versionNumber(versionNumber)
                    .status(ScheduleVersion.Status.DRAFT)
                    .createdBy(request.getOrgId())
                    .generatedAt(java.time.LocalDateTime.now())
                    .build();
            
            version = versionRepository.save(version);
            
            job.setProgress(70);
            jobRepository.save(job);
            
            List<ScheduleAssignment> assignments = new ArrayList<>();
            
            // 尝试使用 DeepSeek AI 排班
            List<PositionStaffing> allStaffings = staffingRepository.findAll();
            List<DeepSeekScheduleService.AiAssignment> aiResult = deepSeekScheduleService.generateSchedule(
                    request.getStartDate(), request.getEndDate(), employees, positions, shifts,
                    employeePositions, employeeShiftTags, allStaffings);
            
            if (aiResult != null && !aiResult.isEmpty()) {
                log.info("使用DeepSeek AI排班结果: {}条记录", aiResult.size());
                Map<Long, Long> empMainPosition = new HashMap<>();
                for (Employee emp : employees) {
                    empMainPosition.put(emp.getId(), emp.getMainPositionId());
                }
                
                for (DeepSeekScheduleService.AiAssignment ai : aiResult) {
                    if (ai.shiftId() == null) continue;
                    
                    Long positionId = empMainPosition.getOrDefault(ai.employeeId(), 
                            employeePositions.getOrDefault(ai.employeeId(), List.of()).stream().findFirst().orElse(1L));
                    
                    assignments.add(ScheduleAssignment.builder()
                            .versionId(version.getId())
                            .employeeId(ai.employeeId())
                            .positionId(positionId)
                            .shiftId(ai.shiftId())
                            .workDate(LocalDate.parse(ai.date()))
                            .status(ScheduleAssignment.Status.ASSIGNED)
                            .build());
                }
            } else {
                log.info("DeepSeek AI不可用，使用规则引擎排班");
                assignments = generateByRuleEngine(version.getId(), request.getStartDate(), request.getEndDate(),
                        employees, positions, shifts, employeePositions, employeeShiftTags);
            }
            
            assignmentRepository.saveAll(assignments);
            
            job.setProgress(90);
            jobRepository.save(job);
            
            Thread.sleep(500);
            
            job.setStatus(ScheduleGenerationJob.Status.SUCCESS);
            job.setProgress(100);
            jobRepository.save(job);
            
            log.info("排班生成完成: jobId={}, versionId={}", jobId, version.getId());
            
        } catch (Exception e) {
            log.error("排班生成失败: {}", e.getMessage(), e);
            ScheduleGenerationJob job = jobRepository.findById(jobId).orElse(null);
            if (job != null) {
                job.setStatus(ScheduleGenerationJob.Status.FAILED);
                job.setErrorMessage(e.getMessage());
                jobRepository.save(job);
            }
        }
    }
    
    @Transactional
    public void cancelJob(String jobId) {
        ScheduleGenerationJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("生成任务", 0L));
        
        if (job.getStatus() == ScheduleGenerationJob.Status.RUNNING) {
            job.setStatus(ScheduleGenerationJob.Status.FAILED);
            job.setErrorMessage("任务已取消");
            jobRepository.save(job);
        }
    }
    
    private ScheduleGenerationJobResponse toJobResponse(ScheduleGenerationJob job) {
        String orgName = organizationUnitRepository.findById(job.getOrgId())
                .map(OrganizationUnit::getName)
                .orElse(null);
        
        String createdByName = userRepository.findById(job.getCreatedBy())
                .map(User::getUsername)
                .orElse(null);
        
        return ScheduleGenerationJobResponse.builder()
                .id(job.getId())
                .orgId(job.getOrgId())
                .orgName(orgName)
                .startDate(job.getStartDate())
                .endDate(job.getEndDate())
                .status(job.getStatus().name())
                .progress(job.getProgress())
                .errorMessage(job.getErrorMessage())
                .createdBy(job.getCreatedBy())
                .createdByName(createdByName)
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .build();
    }
    
    private int shiftOrder(String code) {
        if (code == null) return 0;
        return switch (code.toUpperCase()) {
            case "NIGHT" -> 1;
            case "EVENING" -> 2;
            case "AFTERNOON" -> 3;
            case "MORNING" -> 4;
            default -> 5;
        };
    }

    private List<ScheduleAssignment> generateByRuleEngine(
            Long versionId,
            LocalDate startDate,
            LocalDate endDate,
            List<Employee> employees,
            List<Position> positions,
            List<ShiftTemplate> shifts,
            Map<Long, List<Long>> employeePositions,
            Map<Long, List<String>> employeeShiftTags) {

        List<ScheduleAssignment> assignments = new ArrayList<>();
        Map<LocalDate, Set<Long>> dailyAssignedEmployees = new HashMap<>();

        Map<Long, List<PositionStaffing>> staffingByShift = new LinkedHashMap<>();
        for (Position position : positions) {
            List<PositionStaffing> staffings = staffingRepository.findByPositionId(position.getId());
            for (PositionStaffing staffing : staffings) {
                staffingByShift.computeIfAbsent(staffing.getShiftId(), k -> new ArrayList<>()).add(staffing);
            }
        }

        List<Long> sortedShiftIds = staffingByShift.keySet().stream()
                .sorted((a, b) -> {
                    int orderA = shifts.stream().filter(s -> s.getId().equals(a))
                            .map(s -> shiftOrder(s.getCode())).findFirst().orElse(0);
                    int orderB = shifts.stream().filter(s -> s.getId().equals(b))
                            .map(s -> shiftOrder(s.getCode())).findFirst().orElse(0);
                    return orderA - orderB;
                })
                .collect(Collectors.toList());

        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            final LocalDate today = currentDate;
            dailyAssignedEmployees.put(today, new HashSet<>());

            for (Long shiftId : sortedShiftIds) {
                ShiftTemplate shift = shifts.stream()
                        .filter(s -> s.getId().equals(shiftId))
                        .findFirst().orElse(null);
                if (shift == null) continue;

                List<PositionStaffing> shiftStaffings = staffingByShift.get(shiftId);

                for (PositionStaffing staffing : shiftStaffings) {
                    Long positionId = staffing.getPositionId();

                    List<Employee> eligibleEmployees = employees.stream()
                            .filter(e -> {
                                List<Long> empPositions = employeePositions.getOrDefault(e.getId(), Collections.emptyList());
                                return empPositions.contains(positionId);
                            })
                            .filter(e -> {
                                Set<Long> assigned = dailyAssignedEmployees.get(today);
                                return assigned == null || !assigned.contains(e.getId());
                            })
                            .filter(e -> {
                                List<String> empTags = employeeShiftTags.getOrDefault(e.getId(), Collections.emptyList());
                                return empTags.isEmpty() || empTags.contains(shift.getCode());
                            })
                            .collect(Collectors.toList());

                    int targetCount = staffing.getTargetCount();
                    Collections.shuffle(eligibleEmployees);

                    int assignedCount = 0;
                    for (Employee emp : eligibleEmployees) {
                        if (assignedCount >= targetCount) break;

                        assignments.add(ScheduleAssignment.builder()
                                .versionId(versionId)
                                .employeeId(emp.getId())
                                .positionId(positionId)
                                .shiftId(shift.getId())
                                .workDate(today)
                                .status(ScheduleAssignment.Status.ASSIGNED)
                                .build());

                        dailyAssignedEmployees.get(today).add(emp.getId());
                        assignedCount++;
                    }
                }
            }
            currentDate = currentDate.plusDays(1);
        }

        int totalDays = (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;
        int minRestDays = Math.max(1, totalDays / 7);

        Map<Long, Integer> weeklyWorkDays = new HashMap<>();
        for (ScheduleAssignment ass : assignments) {
            weeklyWorkDays.merge(ass.getEmployeeId(), 1, Integer::sum);
        }

        List<ScheduleAssignment> toRemove = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : weeklyWorkDays.entrySet()) {
            Long empId = entry.getKey();
            int workDays = entry.getValue();
            int maxWorkDays = totalDays - minRestDays;

            if (workDays > maxWorkDays) {
                int removeCount = workDays - maxWorkDays;
                List<ScheduleAssignment> empAssignments = assignments.stream()
                        .filter(a -> a.getEmployeeId().equals(empId))
                        .collect(Collectors.toList());
                Collections.shuffle(empAssignments);

                for (int i = 0; i < removeCount && i < empAssignments.size(); i++) {
                    toRemove.add(empAssignments.get(i));
                }
            }
        }
        assignments.removeAll(toRemove);

        return assignments;
    }
}

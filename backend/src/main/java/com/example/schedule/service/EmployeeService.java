
package com.example.schedule.service;

import com.example.schedule.dto.request.EmployeeCreateRequest;
import com.example.schedule.dto.request.EmployeeImportRequest;
import com.example.schedule.dto.request.EmployeeUpdateRequest;
import com.example.schedule.dto.response.EmployeeImportResultResponse;
import com.example.schedule.dto.response.EmployeeResponse;
import com.example.schedule.entity.Employee;
import com.example.schedule.entity.EmployeePosition;
import com.example.schedule.entity.EmployeeShiftTag;
import com.example.schedule.entity.Position;
import com.example.schedule.exception.BusinessException;
import com.example.schedule.exception.ResourceNotFoundException;
import com.example.schedule.repository.EmployeePositionRepository;
import com.example.schedule.repository.EmployeeRepository;
import com.example.schedule.repository.EmployeeShiftTagRepository;
import com.example.schedule.repository.PositionRepository;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService {
    
    private final EmployeeRepository employeeRepository;
    private final PositionRepository positionRepository;
    private final EmployeePositionRepository employeePositionRepository;
    private final EmployeeShiftTagRepository employeeShiftTagRepository;
    
    public Page<EmployeeResponse> getAll(int page, int pageSize) {
        Pageable pageable = PageRequest.of(page, pageSize);
        return employeeRepository.findAll(pageable)
                .map(this::toResponse);
    }
    
    public List<EmployeeResponse> getByStatus(String status) {
        Employee.Status statusEnum = Employee.Status.valueOf(status.toUpperCase());
        return employeeRepository.findByStatus(statusEnum).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public EmployeeResponse getById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("员工", id));
        return toResponse(employee);
    }
    
    public EmployeeResponse getByEmployeeNo(String employeeNo) {
        Employee employee = employeeRepository.findByEmployeeNo(employeeNo)
                .orElseThrow(() -> new ResourceNotFoundException("员工工号: " + employeeNo));
        return toResponse(employee);
    }
    
    @Transactional
    public EmployeeResponse create(EmployeeCreateRequest request) {
        if (employeeRepository.existsByEmployeeNo(request.getEmployeeNo())) {
            throw new BusinessException(com.example.schedule.common.ErrorCode.DUPLICATE_KEY, "工号已存在");
        }
        
        if (request.getMainPositionId() != null) {
            positionRepository.findById(request.getMainPositionId())
                    .orElseThrow(() -> new ResourceNotFoundException("岗位", request.getMainPositionId()));
        }
        
        Employee employee = Employee.builder()
                .name(request.getName())
                .employeeNo(request.getEmployeeNo())
                .mainPositionId(request.getMainPositionId())
                .phone(request.getPhone())
                .email(request.getEmail())
                .status(Employee.Status.ACTIVE)
                .unavailableRules(request.getUnavailableRules())
                .build();
        
        Employee saved = employeeRepository.save(employee);
        
        if (request.getPositionIds() != null) {
            for (Long positionId : request.getPositionIds()) {
                employeePositionRepository.save(
                        EmployeePosition.builder()
                                .id(EmployeePosition.EmployeePositionId.builder()
                                        .employeeId(saved.getId())
                                        .positionId(positionId)
                                        .build())
                                .build()
                );
            }
        }
        
        if (request.getShiftTags() != null) {
            for (String tag : request.getShiftTags()) {
                employeeShiftTagRepository.save(
                        EmployeeShiftTag.builder()
                                .id(EmployeeShiftTag.EmployeeShiftTagId.builder()
                                        .employeeId(saved.getId())
                                        .shiftTag(tag)
                                        .build())
                                .build()
                );
            }
        }
        
        log.info("创建员工: {}", saved.getId());
        return toResponse(saved);
    }
    
    @Transactional
    public EmployeeResponse update(Long id, EmployeeUpdateRequest request) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("员工", id));
        
        if (request.getName() != null) {
            employee.setName(request.getName());
        }
        if (request.getMainPositionId() != null) {
            positionRepository.findById(request.getMainPositionId())
                    .orElseThrow(() -> new ResourceNotFoundException("岗位", request.getMainPositionId()));
            employee.setMainPositionId(request.getMainPositionId());
        }
        if (request.getPhone() != null) {
            employee.setPhone(request.getPhone());
        }
        if (request.getEmail() != null) {
            employee.setEmail(request.getEmail());
        }
        if (request.getUnavailableRules() != null) {
            employee.setUnavailableRules(request.getUnavailableRules());
        }
        if (request.getStatus() != null) {
            employee.setStatus(Employee.Status.valueOf(request.getStatus().toUpperCase()));
        }
        
        if (request.getPositionIds() != null) {
            employeePositionRepository.deleteByIdEmployeeId(id);
            for (Long positionId : request.getPositionIds()) {
                employeePositionRepository.save(
                        EmployeePosition.builder()
                                .id(EmployeePosition.EmployeePositionId.builder()
                                        .employeeId(id)
                                        .positionId(positionId)
                                        .build())
                                .build()
                );
            }
        }
        
        if (request.getShiftTags() != null) {
            employeeShiftTagRepository.deleteByIdEmployeeId(id);
            for (String tag : request.getShiftTags()) {
                employeeShiftTagRepository.save(
                        EmployeeShiftTag.builder()
                                .id(EmployeeShiftTag.EmployeeShiftTagId.builder()
                                        .employeeId(id)
                                        .shiftTag(tag)
                                        .build())
                                .build()
                );
            }
        }
        
        Employee updated = employeeRepository.save(employee);
        log.info("更新员工: {}", id);
        return toResponse(updated);
    }
    
    @Transactional
    public void delete(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("员工", id));
        
        employee.setStatus(Employee.Status.INACTIVE);
        employeeRepository.save(employee);
        log.info("停用员工: {}", id);
    }
    
    @Transactional
    public EmployeeImportResultResponse importEmployees(EmployeeImportRequest request) {
        List<EmployeeImportResultResponse.ImportError> errors = new ArrayList<>();
        int successCount = 0;
        int failureCount = 0;
        
        try (CSVReader reader = new CSVReader(new StringReader(request.getFileContent()))) {
            List<String[]> rows = reader.readAll();
            int rowNumber = 0;
            
            for (String[] row : rows) {
                rowNumber++;
                if (rowNumber == 1) continue;
                
                try {
                    EmployeeCreateRequest createRequest = parseRow(row, rowNumber, errors);
                    if (createRequest != null) {
                        create(createRequest);
                        successCount++;
                    } else {
                        failureCount++;
                    }
                } catch (Exception e) {
                    errors.add(EmployeeImportResultResponse.ImportError.builder()
                            .rowNumber(rowNumber)
                            .field("row")
                            .message(e.getMessage())
                            .build());
                    failureCount++;
                }
            }
        } catch (CsvException | IOException e) {
            errors.add(EmployeeImportResultResponse.ImportError.builder()
                    .rowNumber(0)
                    .field("file")
                    .message("CSV解析错误: " + e.getMessage())
                    .build());
        }
        
        return EmployeeImportResultResponse.builder()
                .totalRows(errors.size() + successCount + failureCount - 1)
                .successCount(successCount)
                .failureCount(failureCount + errors.size())
                .errors(errors)
                .build();
    }
    
    private EmployeeCreateRequest parseRow(String[] row, int rowNumber, List<EmployeeImportResultResponse.ImportError> errors) {
        if (row.length < 2) {
            errors.add(EmployeeImportResultResponse.ImportError.builder()
                    .rowNumber(rowNumber)
                    .field("name")
                    .message("缺少必填字段")
                    .build());
            return null;
        }
        
        EmployeeCreateRequest request = EmployeeCreateRequest.builder()
                .name(row[0])
                .employeeNo(row[1])
                .build();
        
        if (row.length > 2 && !row[2].isEmpty()) {
            try {
                request.setMainPositionId(Long.parseLong(row[2]));
            } catch (NumberFormatException e) {
                errors.add(EmployeeImportResultResponse.ImportError.builder()
                        .rowNumber(rowNumber)
                        .field("mainPositionId")
                        .message("岗位ID格式错误")
                        .build());
            }
        }
        
        if (row.length > 3) {
            request.setPhone(row[3]);
        }
        if (row.length > 4) {
            request.setEmail(row[4]);
        }
        
        return request;
    }
    
    private EmployeeResponse toResponse(Employee employee) {
        List<Long> positionIds = employeePositionRepository.findByIdEmployeeId(employee.getId())
                .stream()
                .map(ep -> ep.getId().getPositionId())
                .collect(Collectors.toList());
        
        List<String> positionNames = positionIds.stream()
                .map(id -> positionRepository.findById(id).map(Position::getName).orElse(null))
                .filter(n -> n != null)
                .collect(Collectors.toList());
        
        List<String> shiftTags = employeeShiftTagRepository.findByIdEmployeeId(employee.getId())
                .stream()
                .map(est -> est.getId().getShiftTag())
                .collect(Collectors.toList());
        
        String mainPositionName = employee.getMainPositionId() != null
                ? positionRepository.findById(employee.getMainPositionId()).map(Position::getName).orElse(null)
                : null;
        
        return EmployeeResponse.builder()
                .id(employee.getId())
                .name(employee.getName())
                .employeeNo(employee.getEmployeeNo())
                .mainPositionId(employee.getMainPositionId())
                .mainPositionName(mainPositionName)
                .positionIds(positionIds)
                .positionNames(positionNames)
                .shiftTags(shiftTags)
                .phone(employee.getPhone())
                .email(employee.getEmail())
                .status(employee.getStatus().name())
                .unavailableRules(employee.getUnavailableRules())
                .createdAt(employee.getCreatedAt())
                .updatedAt(employee.getUpdatedAt())
                .build();
    }
}

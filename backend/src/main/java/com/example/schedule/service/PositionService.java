
package com.example.schedule.service;

import com.example.schedule.dto.request.PositionCreateRequest;
import com.example.schedule.dto.response.PositionResponse;
import com.example.schedule.entity.Department;
import com.example.schedule.entity.Position;
import com.example.schedule.exception.BusinessException;
import com.example.schedule.exception.ResourceNotFoundException;
import com.example.schedule.repository.DepartmentRepository;
import com.example.schedule.repository.PositionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PositionService {
    
    private final PositionRepository positionRepository;
    private final DepartmentRepository departmentRepository;
    
    public List<PositionResponse> getAll() {
        return positionRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public List<PositionResponse> getByDepartmentId(Long departmentId) {
        return positionRepository.findByDepartmentId(departmentId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public PositionResponse getById(Long id) {
        Position position = positionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("岗位", id));
        return toResponse(position);
    }
    
    @Transactional
    public PositionResponse create(PositionCreateRequest request) {
        if (positionRepository.existsByCode(request.getCode())) {
            throw new BusinessException(com.example.schedule.common.ErrorCode.DUPLICATE_KEY, "编码已存在");
        }
        
        if (request.getDepartmentId() != null) {
            departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("部门", request.getDepartmentId()));
        }
        
        Position position = Position.builder()
                .name(request.getName())
                .code(request.getCode())
                .departmentId(request.getDepartmentId())
                .level(request.getLevel() != null ? request.getLevel() : 1)
                .status(Position.Status.ACTIVE)
                .build();
        
        Position saved = positionRepository.save(position);
        log.info("创建岗位: {}", saved.getId());
        return toResponse(saved);
    }
    
    @Transactional
    public PositionResponse update(Long id, PositionCreateRequest request) {
        Position position = positionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("岗位", id));
        
        if (!position.getCode().equals(request.getCode()) && positionRepository.existsByCode(request.getCode())) {
            throw new BusinessException(com.example.schedule.common.ErrorCode.DUPLICATE_KEY, "编码已存在");
        }
        
        position.setName(request.getName());
        position.setCode(request.getCode());
        
        if (request.getDepartmentId() != null) {
            departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("部门", request.getDepartmentId()));
            position.setDepartmentId(request.getDepartmentId());
        }
        if (request.getLevel() != null) {
            position.setLevel(request.getLevel());
        }
        
        Position updated = positionRepository.save(position);
        log.info("更新岗位: {}", id);
        return toResponse(updated);
    }
    
    @Transactional
    public void delete(Long id) {
        Position position = positionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("岗位", id));
        
        position.setStatus(Position.Status.INACTIVE);
        positionRepository.save(position);
        log.info("停用岗位: {}", id);
    }
    
    private PositionResponse toResponse(Position position) {
        String departmentName = departmentRepository.findById(position.getDepartmentId())
                .map(Department::getName)
                .orElse(null);
        
        return PositionResponse.builder()
                .id(position.getId())
                .name(position.getName())
                .code(position.getCode())
                .departmentId(position.getDepartmentId())
                .departmentName(departmentName)
                .level(position.getLevel())
                .status(position.getStatus().name())
                .createdAt(position.getCreatedAt())
                .updatedAt(position.getUpdatedAt())
                .build();
    }
}

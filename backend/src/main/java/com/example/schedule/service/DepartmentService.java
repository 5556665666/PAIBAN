
package com.example.schedule.service;

import com.example.schedule.dto.request.DepartmentCreateRequest;
import com.example.schedule.dto.response.DepartmentResponse;
import com.example.schedule.entity.Department;
import com.example.schedule.entity.OrganizationUnit;
import com.example.schedule.exception.BusinessException;
import com.example.schedule.exception.ResourceNotFoundException;
import com.example.schedule.repository.DepartmentRepository;
import com.example.schedule.repository.OrganizationUnitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DepartmentService {
    
    private final DepartmentRepository departmentRepository;
    private final OrganizationUnitRepository organizationUnitRepository;
    
    public List<DepartmentResponse> getAll() {
        return departmentRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public List<DepartmentResponse> getByOrgId(Long orgId) {
        return departmentRepository.findByOrgId(orgId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public DepartmentResponse getById(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("部门", id));
        return toResponse(department);
    }
    
    @Transactional
    public DepartmentResponse create(DepartmentCreateRequest request) {
        if (departmentRepository.existsByCode(request.getCode())) {
            throw new BusinessException(com.example.schedule.common.ErrorCode.DUPLICATE_KEY, "编码已存在");
        }
        
        organizationUnitRepository.findById(request.getOrgId())
                .orElseThrow(() -> new ResourceNotFoundException("组织单元", request.getOrgId()));
        
        Department department = Department.builder()
                .name(request.getName())
                .code(request.getCode())
                .orgId(request.getOrgId())
                .parentId(request.getParentId())
                .status(Department.Status.ACTIVE)
                .build();
        
        Department saved = departmentRepository.save(department);
        log.info("创建部门: {}", saved.getId());
        return toResponse(saved);
    }
    
    @Transactional
    public DepartmentResponse update(Long id, DepartmentCreateRequest request) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("部门", id));
        
        if (!department.getCode().equals(request.getCode()) && departmentRepository.existsByCode(request.getCode())) {
            throw new BusinessException(com.example.schedule.common.ErrorCode.DUPLICATE_KEY, "编码已存在");
        }
        
        department.setName(request.getName());
        department.setCode(request.getCode());
        if (request.getOrgId() != null) {
            organizationUnitRepository.findById(request.getOrgId())
                    .orElseThrow(() -> new ResourceNotFoundException("组织单元", request.getOrgId()));
            department.setOrgId(request.getOrgId());
        }
        department.setParentId(request.getParentId());
        
        Department updated = departmentRepository.save(department);
        log.info("更新部门: {}", id);
        return toResponse(updated);
    }
    
    @Transactional
    public void delete(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("部门", id));
        
        department.setStatus(Department.Status.INACTIVE);
        departmentRepository.save(department);
        log.info("停用部门: {}", id);
    }
    
    private DepartmentResponse toResponse(Department department) {
        String orgName = organizationUnitRepository.findById(department.getOrgId())
                .map(OrganizationUnit::getName)
                .orElse(null);
        
        return DepartmentResponse.builder()
                .id(department.getId())
                .name(department.getName())
                .code(department.getCode())
                .orgId(department.getOrgId())
                .orgName(orgName)
                .parentId(department.getParentId())
                .status(department.getStatus().name())
                .createdAt(department.getCreatedAt())
                .updatedAt(department.getUpdatedAt())
                .build();
    }
}

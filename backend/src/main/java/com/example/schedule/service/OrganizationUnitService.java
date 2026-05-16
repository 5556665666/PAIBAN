
package com.example.schedule.service;

import com.example.schedule.dto.request.OrganizationUnitCreateRequest;
import com.example.schedule.dto.request.OrganizationUnitUpdateRequest;
import com.example.schedule.dto.response.OrganizationUnitResponse;
import com.example.schedule.entity.OrganizationUnit;
import com.example.schedule.exception.BusinessException;
import com.example.schedule.exception.ResourceNotFoundException;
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
public class OrganizationUnitService {
    
    private final OrganizationUnitRepository organizationUnitRepository;
    
    public List<OrganizationUnitResponse> getAll() {
        return organizationUnitRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public List<OrganizationUnitResponse> getByStatus(String status) {
        OrganizationUnit.Status statusEnum = OrganizationUnit.Status.valueOf(status.toUpperCase());
        return organizationUnitRepository.findByStatus(statusEnum).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public OrganizationUnitResponse getById(Long id) {
        OrganizationUnit orgUnit = organizationUnitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("组织单元", id));
        return toResponse(orgUnit);
    }
    
    @Transactional
    public OrganizationUnitResponse create(OrganizationUnitCreateRequest request) {
        if (organizationUnitRepository.existsByCode(request.getCode())) {
            throw new BusinessException(com.example.schedule.common.ErrorCode.DUPLICATE_KEY, "编码已存在");
        }
        
        OrganizationUnit orgUnit = OrganizationUnit.builder()
                .name(request.getName())
                .code(request.getCode())
                .type(OrganizationUnit.OrgType.valueOf(request.getType().toUpperCase()))
                .parentId(request.getParentId())
                .status(OrganizationUnit.Status.ACTIVE)
                .build();
        
        OrganizationUnit saved = organizationUnitRepository.save(orgUnit);
        log.info("创建组织单元: {}", saved.getId());
        return toResponse(saved);
    }
    
    @Transactional
    public OrganizationUnitResponse update(Long id, OrganizationUnitUpdateRequest request) {
        OrganizationUnit orgUnit = organizationUnitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("组织单元", id));
        
        if (request.getName() != null) {
            orgUnit.setName(request.getName());
        }
        if (request.getParentId() != null) {
            orgUnit.setParentId(request.getParentId());
        }
        if (request.getStatus() != null) {
            orgUnit.setStatus(OrganizationUnit.Status.valueOf(request.getStatus().toUpperCase()));
        }
        
        OrganizationUnit updated = organizationUnitRepository.save(orgUnit);
        log.info("更新组织单元: {}", id);
        return toResponse(updated);
    }
    
    @Transactional
    public void delete(Long id) {
        OrganizationUnit orgUnit = organizationUnitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("组织单元", id));
        
        if (!organizationUnitRepository.findByParentId(id).isEmpty()) {
            throw new BusinessException(com.example.schedule.common.ErrorCode.CONFLICT_REVISION, "存在子组织单元，无法删除");
        }
        
        organizationUnitRepository.delete(orgUnit);
        log.info("删除组织单元: {}", id);
    }
    
    private OrganizationUnitResponse toResponse(OrganizationUnit orgUnit) {
        return OrganizationUnitResponse.builder()
                .id(orgUnit.getId())
                .name(orgUnit.getName())
                .code(orgUnit.getCode())
                .type(orgUnit.getType().name())
                .parentId(orgUnit.getParentId())
                .status(orgUnit.getStatus().name())
                .createdAt(orgUnit.getCreatedAt())
                .updatedAt(orgUnit.getUpdatedAt())
                .build();
    }
}

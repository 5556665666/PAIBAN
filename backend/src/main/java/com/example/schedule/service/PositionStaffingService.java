
package com.example.schedule.service;

import com.example.schedule.dto.request.PositionStaffingRequest;
import com.example.schedule.entity.PositionStaffing;
import com.example.schedule.exception.ResourceNotFoundException;
import com.example.schedule.repository.PositionRepository;
import com.example.schedule.repository.PositionStaffingRepository;
import com.example.schedule.repository.ShiftTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PositionStaffingService {
    
    private final PositionStaffingRepository positionStaffingRepository;
    private final PositionRepository positionRepository;
    private final ShiftTemplateRepository shiftTemplateRepository;
    
    public List<PositionStaffing> getByPositionId(Long positionId) {
        return positionStaffingRepository.findByPositionId(positionId);
    }
    
    public PositionStaffing getById(Long id) {
        return positionStaffingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("岗位编制", id));
    }
    
    @Transactional
    public void setStaffing(PositionStaffingRequest request) {
        positionRepository.findById(request.getPositionId())
                .orElseThrow(() -> new ResourceNotFoundException("岗位", request.getPositionId()));
        
        for (PositionStaffingRequest.StaffingDetail detail : request.getStaffingDetails()) {
            shiftTemplateRepository.findById(detail.getShiftId())
                    .orElseThrow(() -> new ResourceNotFoundException("班次", detail.getShiftId()));
            
            PositionStaffing existing = positionStaffingRepository
                    .findByPositionIdAndShiftId(request.getPositionId(), detail.getShiftId())
                    .orElse(null);
            
            if (existing != null) {
                existing.setMinCount(detail.getMinCount());
                existing.setTargetCount(detail.getTargetCount());
                existing.setMaxCount(detail.getMaxCount());
                positionStaffingRepository.save(existing);
            } else {
                PositionStaffing staffing = PositionStaffing.builder()
                        .positionId(request.getPositionId())
                        .shiftId(detail.getShiftId())
                        .minCount(detail.getMinCount())
                        .targetCount(detail.getTargetCount())
                        .maxCount(detail.getMaxCount())
                        .build();
                positionStaffingRepository.save(staffing);
            }
        }
        
        log.info("设置岗位编制: positionId={}", request.getPositionId());
    }
    
    @Transactional
    public void delete(Long id) {
        PositionStaffing staffing = positionStaffingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("岗位编制", id));
        
        positionStaffingRepository.delete(staffing);
        log.info("删除岗位编制: {}", id);
    }
}

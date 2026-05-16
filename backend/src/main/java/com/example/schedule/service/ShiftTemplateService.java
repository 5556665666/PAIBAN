
package com.example.schedule.service;

import com.example.schedule.dto.request.ShiftTemplateCreateRequest;
import com.example.schedule.dto.response.ShiftTemplateResponse;
import com.example.schedule.entity.ShiftTemplate;
import com.example.schedule.exception.BusinessException;
import com.example.schedule.exception.ResourceNotFoundException;
import com.example.schedule.repository.ShiftTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShiftTemplateService {
    
    private final ShiftTemplateRepository shiftTemplateRepository;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    
    public List<ShiftTemplateResponse> getAll() {
        return shiftTemplateRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
    
    public ShiftTemplateResponse getById(Long id) {
        ShiftTemplate shift = shiftTemplateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("班次模板", id));
        return toResponse(shift);
    }
    
    @Transactional
    public ShiftTemplateResponse create(ShiftTemplateCreateRequest request) {
        if (shiftTemplateRepository.existsByCode(request.getCode())) {
            throw new BusinessException(com.example.schedule.common.ErrorCode.DUPLICATE_KEY, "编码已存在");
        }
        
        validateTimeRange(request.getStartTime(), request.getEndTime());
        
        ShiftTemplate shift = ShiftTemplate.builder()
                .name(request.getName())
                .code(request.getCode())
                .startTime(LocalTime.parse(request.getStartTime(), TIME_FORMATTER))
                .endTime(LocalTime.parse(request.getEndTime(), TIME_FORMATTER))
                .isCrossDay(request.getIsCrossDay() != null ? request.getIsCrossDay() : false)
                .isNightShift(request.getIsNightShift() != null ? request.getIsNightShift() : false)
                .color(request.getColor())
                .description(request.getDescription())
                .breakDuration(request.getBreakDuration() != null ? request.getBreakDuration() : 0)
                .build();
        
        ShiftTemplate saved = shiftTemplateRepository.save(shift);
        log.info("创建班次模板: {}", saved.getId());
        return toResponse(saved);
    }
    
    @Transactional
    public ShiftTemplateResponse update(Long id, ShiftTemplateCreateRequest request) {
        ShiftTemplate shift = shiftTemplateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("班次模板", id));
        
        if (!shift.getCode().equals(request.getCode()) && shiftTemplateRepository.existsByCode(request.getCode())) {
            throw new BusinessException(com.example.schedule.common.ErrorCode.DUPLICATE_KEY, "编码已存在");
        }
        
        validateTimeRange(request.getStartTime(), request.getEndTime());
        
        shift.setName(request.getName());
        shift.setCode(request.getCode());
        shift.setStartTime(LocalTime.parse(request.getStartTime(), TIME_FORMATTER));
        shift.setEndTime(LocalTime.parse(request.getEndTime(), TIME_FORMATTER));
        if (request.getIsCrossDay() != null) {
            shift.setIsCrossDay(request.getIsCrossDay());
        }
        if (request.getIsNightShift() != null) {
            shift.setIsNightShift(request.getIsNightShift());
        }
        shift.setColor(request.getColor());
        shift.setDescription(request.getDescription());
        if (request.getBreakDuration() != null) {
            shift.setBreakDuration(request.getBreakDuration());
        }
        
        ShiftTemplate updated = shiftTemplateRepository.save(shift);
        log.info("更新班次模板: {}", id);
        return toResponse(updated);
    }
    
    @Transactional
    public void delete(Long id) {
        ShiftTemplate shift = shiftTemplateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("班次模板", id));
        
        shiftTemplateRepository.delete(shift);
        log.info("删除班次模板: {}", id);
    }
    
    private void validateTimeRange(String startTimeStr, String endTimeStr) {
        LocalTime startTime = LocalTime.parse(startTimeStr, TIME_FORMATTER);
        LocalTime endTime = LocalTime.parse(endTimeStr, TIME_FORMATTER);
        
        if (startTime.equals(endTime)) {
            throw new BusinessException(com.example.schedule.common.ErrorCode.VALIDATION_ERROR, "开始时间和结束时间不能相同");
        }
    }
    
    private ShiftTemplateResponse toResponse(ShiftTemplate shift) {
        return ShiftTemplateResponse.builder()
                .id(shift.getId())
                .name(shift.getName())
                .code(shift.getCode())
                .startTime(shift.getStartTime())
                .endTime(shift.getEndTime())
                .isCrossDay(shift.getIsCrossDay())
                .isNightShift(shift.getIsNightShift())
                .color(shift.getColor())
                .description(shift.getDescription())
                .breakDuration(shift.getBreakDuration())
                .createdAt(shift.getCreatedAt())
                .updatedAt(shift.getUpdatedAt())
                .build();
    }
}

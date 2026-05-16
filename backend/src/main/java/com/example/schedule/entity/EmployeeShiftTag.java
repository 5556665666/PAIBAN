
package com.example.schedule.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "employee_shift_tag")
public class EmployeeShiftTag {
    
    @EmbeddedId
    private EmployeeShiftTagId id;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    @Embeddable
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmployeeShiftTagId {
        @Column(name = "employee_id")
        private Long employeeId;
        
        @Column(name = "shift_tag", length = 50)
        private String shiftTag;
    }
}

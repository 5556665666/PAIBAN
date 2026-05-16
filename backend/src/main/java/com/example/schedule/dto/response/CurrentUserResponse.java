
package com.example.schedule.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CurrentUserResponse {
    
    private Long id;
    private String username;
    private String role;
    private Long employeeId;
    private String employeeName;
    private String employeeNo;
}

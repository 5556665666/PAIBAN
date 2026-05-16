
package com.example.schedule.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeImportRequest {
    
    @NotBlank(message = "文件内容不能为空")
    private String fileContent;
    
    private String fileType;
}


package com.example.schedule.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationUnitCreateRequest {
    
    @NotBlank(message = "名称不能为空")
    private String name;
    
    @NotBlank(message = "编码不能为空")
    private String code;
    
    @NotBlank(message = "类型不能为空")
    private String type;
    
    private Long parentId;
}

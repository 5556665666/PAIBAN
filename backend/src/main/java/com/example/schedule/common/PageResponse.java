
package com.example.schedule.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {
    private List<T> content;
    private int page;
    private int pageSize;
    private long total;
    
    public static <T> PageResponse<T> of(List<T> content, int page, int pageSize, long total) {
        return PageResponse.<T>builder()
                .content(content)
                .page(page)
                .pageSize(pageSize)
                .total(total)
                .build();
    }
}

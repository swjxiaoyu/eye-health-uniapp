package com.eyehealth.common.dto;

import lombok.Data;

/**
 * 分页查询DTO
 */
@Data
public class PageDTO {
    
    /**
     * 当前页码
     */
    private Integer current = 1;
    
    /**
     * 每页大小
     */
    private Integer size = 10;
    
    /**
     * 排序字段
     */
    private String orderBy;
    
    /**
     * 排序方向 asc/desc
     */
    private String orderDirection = "desc";
}


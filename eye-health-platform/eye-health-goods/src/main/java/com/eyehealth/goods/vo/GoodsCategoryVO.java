package com.eyehealth.goods.vo;

import lombok.Data;

/**
 * 商品分类VO
 */
@Data
public class GoodsCategoryVO {
    
    /**
     * 分类ID
     */
    private Long id;
    
    /**
     * 分类名称
     */
    private String name;
    
    /**
     * 父分类ID
     */
    private Long parentId;
    
    /**
     * 分类层级
     */
    private Integer level;
    
    /**
     * 排序
     */
    private Integer sortOrder;
    
    /**
     * 分类图标
     */
    private String icon;
    
    /**
     * 状态 0-禁用 1-启用
     */
    private Integer status;
}

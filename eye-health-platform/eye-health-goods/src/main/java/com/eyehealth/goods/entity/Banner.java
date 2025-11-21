package com.eyehealth.goods.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 轮播图实体类
 */
@Data
@TableName("banner")
public class Banner {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 标题
     */
    private String title;
    
    /**
     * 描述
     */
    private String description;
    
    /**
     * 图片URL
     */
    private String image;
    
    /**
     * 跳转链接
     */
    private String linkUrl;
    
    /**
     * 链接类型 0-无链接 1-商品详情 2-分类页面 3-外部链接
     */
    private Integer linkType;
    
    /**
     * 链接值（商品ID、分类ID或外部URL）
     */
    private String linkValue;
    
    /**
     * 排序顺序，数字越小越靠前
     */
    private Integer sortOrder;
    
    /**
     * 状态 0-禁用 1-启用
     */
    private Integer status;
    
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 点击次数
     */
    private Integer clickCount;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedTime;
    
    /**
     * 是否删除 0-未删除 1-已删除
     */
    private Integer deleted;
}










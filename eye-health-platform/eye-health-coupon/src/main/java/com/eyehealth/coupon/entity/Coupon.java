package com.eyehealth.coupon.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.eyehealth.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("coupon")
public class Coupon extends BaseEntity {
    
    /**
     * 优惠券名称
     */
    private String name;
    
    /**
     * 类型 1-满减券 2-折扣券 3-代金券
     */
    private Integer type;
    
    /**
     * 优惠金额
     */
    private BigDecimal discountAmount;
    
    /**
     * 折扣率
     */
    private BigDecimal discountRate;
    
    /**
     * 最低消费金额
     */
    private BigDecimal minAmount;
    
    /**
     * 最大优惠金额
     */
    private BigDecimal maxDiscount;
    
    /**
     * 发放总数
     */
    private Integer totalCount;
    
    /**
     * 已使用数量
     */
    private Integer usedCount;
    
    /**
     * 有效期开始时间
     */
    private LocalDateTime validStartTime;
    
    /**
     * 有效期结束时间
     */
    private LocalDateTime validEndTime;
    
    /**
     * 状态 0-禁用 1-启用
     */
    private Integer status;
}









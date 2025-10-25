package com.eyehealth.coupon.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券VO
 */
@Data
public class CouponVO {
    
    private Long id;
    
    /**
     * 优惠券名称
     */
    private String name;
    
    /**
     * 优惠券类型：1-满减券，2-折扣券，3-免邮券
     */
    private Integer type;
    
    /**
     * 优惠券类型名称
     */
    private String typeName;
    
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
     * 优惠券描述
     */
    private String description;
    
    /**
     * 有效期开始时间
     */
    private String validStartTime;
    
    /**
     * 有效期结束时间
     */
    private String validEndTime;
    
    /**
     * 是否可领取
     */
    private Boolean canReceive;
    
    /**
     * 是否已领取
     */
    private Boolean isReceived;
    
    /**
     * 剩余数量
     */
    private Integer remainingCount;
    
    /**
     * 优惠券状态：1-未使用，2-已使用，3-已过期
     */
    private Integer status;
    
    /**
     * 状态名称
     */
    private String statusName;
    
    /**
     * 使用时间
     */
    private String usedTime;
    
    /**
     * 订单ID
     */
    private Long orderId;
}

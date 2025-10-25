package com.eyehealth.order.vo;

import lombok.Data;

/**
 * 订单地址VO
 */
@Data
public class OrderAddressVO {
    
    /**
     * 地址ID
     */
    private Long id;
    
    /**
     * 收货人姓名
     */
    private String name;
    
    /**
     * 收货人电话
     */
    private String phone;
    
    /**
     * 省份
     */
    private String province;
    
    /**
     * 城市
     */
    private String city;
    
    /**
     * 区县
     */
    private String district;
    
    /**
     * 详细地址
     */
    private String address;
    
    /**
     * 是否默认地址
     */
    private Integer isDefault;
}

package com.eyehealth.user.service;

import com.eyehealth.user.entity.UserAddress;

import java.util.List;

/**
 * 用户地址服务接口
 */
public interface UserAddressService {
    
    /**
     * 添加地址
     */
    UserAddress addAddress(UserAddress userAddress);
    
    /**
     * 更新地址
     */
    UserAddress updateAddress(UserAddress userAddress);
    
    /**
     * 删除地址
     */
    void deleteAddress(Long addressId);
    
    /**
     * 根据ID查询地址
     */
    UserAddress getAddressById(Long addressId);
    
    /**
     * 获取用户地址列表
     */
    List<UserAddress> getUserAddressList(Long userId);
    
    /**
     * 获取用户默认地址
     */
    UserAddress getDefaultAddress(Long userId);
    
    /**
     * 设置默认地址
     */
    void setDefaultAddress(Long userId, Long addressId);
}

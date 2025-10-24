package com.eyehealth.user.service.impl;

import com.eyehealth.user.entity.UserAddress;
import com.eyehealth.user.mapper.UserAddressMapper;
import com.eyehealth.user.service.UserAddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户地址服务实现类
 */
@Service
public class UserAddressServiceImpl implements UserAddressService {
    
    @Autowired
    private UserAddressMapper userAddressMapper;
    
    @Override
    public UserAddress addAddress(UserAddress userAddress) {
        // 设置创建时间
        userAddress.setCreatedTime(LocalDateTime.now());
        userAddress.setUpdatedTime(LocalDateTime.now());
        userAddress.setDeleted(0);
        
        // 如果是第一个地址，自动设为默认地址
        List<UserAddress> existingAddresses = userAddressMapper.findByUserId(userAddress.getUserId());
        if (existingAddresses.isEmpty()) {
            userAddress.setIsDefault(1);
        } else {
            userAddress.setIsDefault(0);
        }
        
        userAddressMapper.insert(userAddress);
        return userAddress;
    }
    
    @Override
    public UserAddress updateAddress(UserAddress userAddress) {
        userAddress.setUpdatedTime(LocalDateTime.now());
        userAddressMapper.updateById(userAddress);
        return userAddress;
    }
    
    @Override
    public void deleteAddress(Long addressId) {
        userAddressMapper.deleteById(addressId);
    }
    
    @Override
    public UserAddress getAddressById(Long addressId) {
        return userAddressMapper.selectById(addressId);
    }
    
    @Override
    public List<UserAddress> getUserAddressList(Long userId) {
        return userAddressMapper.findByUserId(userId);
    }
    
    @Override
    public UserAddress getDefaultAddress(Long userId) {
        return userAddressMapper.findDefaultByUserId(userId);
    }
    
    @Override
    public void setDefaultAddress(Long userId, Long addressId) {
        // 先取消所有默认地址
        List<UserAddress> allAddresses = userAddressMapper.findByUserId(userId);
        for (UserAddress address : allAddresses) {
            if (address.getIsDefault() == 1) {
                address.setIsDefault(0);
                address.setUpdatedTime(LocalDateTime.now());
                userAddressMapper.updateById(address);
            }
        }
        
        // 设置新的默认地址
        UserAddress targetAddress = userAddressMapper.selectById(addressId);
        if (targetAddress != null && targetAddress.getUserId().equals(userId)) {
            targetAddress.setIsDefault(1);
            targetAddress.setUpdatedTime(LocalDateTime.now());
            userAddressMapper.updateById(targetAddress);
        }
    }
}

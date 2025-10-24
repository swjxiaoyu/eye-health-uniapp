package com.eyehealth.user.controller;


import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.user.entity.UserAddress;
import com.eyehealth.user.service.UserAddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户地址控制器
 */
@RestController
@RequestMapping("/address")
public class UserAddressController {
    
    @Autowired
    private UserAddressService userAddressService;
    
    /**
     * 获取用户地址列表
     */
    @GetMapping("/list")
    public ResultVO<List<UserAddress>> getAddressList(@RequestHeader(value = "userId", required = false) Long userId) {
        // 暂时使用测试用户ID，后续可以添加token解析逻辑
        if (userId == null) {
            userId = 1L; // 使用测试用户ID
        }
        List<UserAddress> addressList = userAddressService.getUserAddressList(userId);
        return ResultVO.success(addressList);
    }
    
    /**
     * 获取用户默认地址
     */
    @GetMapping("/default")
    public ResultVO<UserAddress> getDefaultAddress(@RequestHeader(value = "userId", required = false) Long userId) {
        // 暂时使用测试用户ID，后续可以添加token解析逻辑
        if (userId == null) {
            userId = 1L; // 使用测试用户ID
        }
        UserAddress defaultAddress = userAddressService.getDefaultAddress(userId);
        return ResultVO.success(defaultAddress);
    }
    
    /**
     * 根据ID获取地址详情
     */
    @GetMapping("/{id}")
    public ResultVO<UserAddress> getAddressById(@PathVariable Long id) {
        UserAddress address = userAddressService.getAddressById(id);
        return ResultVO.success(address);
    }
    
    /**
     * 添加地址
     */
    @PostMapping("/add")
    public ResultVO<UserAddress> addAddress(@RequestHeader(value = "userId", required = false) Long userId,
                                           @RequestBody UserAddress userAddress) {
        // 暂时使用测试用户ID，后续可以添加token解析逻辑
        if (userId == null) {
            userId = 1L; // 使用测试用户ID
        }
        userAddress.setUserId(userId);
        UserAddress savedAddress = userAddressService.addAddress(userAddress);
        return ResultVO.success(savedAddress);
    }
    
    /**
     * 更新地址
     */
    @PutMapping("/update")
    public ResultVO<UserAddress> updateAddress(@RequestBody UserAddress userAddress) {
        UserAddress updatedAddress = userAddressService.updateAddress(userAddress);
        return ResultVO.success(updatedAddress);
    }
    
    /**
     * 删除地址
     */
    @DeleteMapping("/delete/{id}")
    public ResultVO<Void> deleteAddress(@PathVariable Long id) {
        userAddressService.deleteAddress(id);
        return ResultVO.success("删除成功");
    }
    
    /**
     * 设置默认地址
     */
    @PutMapping("/set-default/{id}")
    public ResultVO<Void> setDefaultAddress(@RequestHeader(value = "userId", required = false) Long userId,
                                          @PathVariable Long id) {
        // 暂时使用测试用户ID，后续可以添加token解析逻辑
        if (userId == null) {
            userId = 1L; // 使用测试用户ID
        }
        userAddressService.setDefaultAddress(userId, id);
        return ResultVO.success("设置默认地址成功");
    }
}

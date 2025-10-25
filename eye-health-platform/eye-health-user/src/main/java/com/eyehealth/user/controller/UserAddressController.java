package com.eyehealth.user.controller;

import com.eyehealth.common.context.UserContext;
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
    public ResultVO<List<UserAddress>> getAddressList() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        List<UserAddress> addressList = userAddressService.getUserAddressList(userId);
        return ResultVO.success(addressList);
    }
    
    /**
     * 获取用户默认地址
     */
    @GetMapping("/default")
    public ResultVO<UserAddress> getDefaultAddress() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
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
    public ResultVO<UserAddress> addAddress(@RequestBody UserAddress userAddress) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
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
    public ResultVO<Void> setDefaultAddress(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        userAddressService.setDefaultAddress(userId, id);
        return ResultVO.success("设置默认地址成功");
    }
}

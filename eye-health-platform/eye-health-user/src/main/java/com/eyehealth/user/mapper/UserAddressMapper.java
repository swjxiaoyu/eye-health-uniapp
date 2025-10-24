package com.eyehealth.user.mapper;

import com.eyehealth.user.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户地址Mapper接口
 */
@Mapper
public interface UserAddressMapper {
    
    /**
     * 插入地址
     */
    int insert(UserAddress userAddress);
    
    /**
     * 根据ID查询地址
     */
    UserAddress selectById(@Param("id") Long id);
    
    /**
     * 根据ID更新地址
     */
    int updateById(UserAddress userAddress);
    
    /**
     * 根据ID删除地址
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 根据用户ID查询地址列表
     */
    List<UserAddress> findByUserId(@Param("userId") Long userId);
    
    /**
     * 查询用户默认地址
     */
    UserAddress findDefaultByUserId(@Param("userId") Long userId);
}

package com.eyehealth.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eyehealth.user.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户地址Mapper接口
 */
@Mapper
public interface UserAddressMapper extends BaseMapper<UserAddress> {
    
    /**
     * 根据用户ID查询地址列表
     */
    List<UserAddress> findByUserId(@Param("userId") Long userId);
    
    /**
     * 查询用户默认地址
     */
    UserAddress findDefaultByUserId(@Param("userId") Long userId);
}

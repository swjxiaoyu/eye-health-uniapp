package com.eyehealth.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eyehealth.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    /**
     * 根据用户名查询用户
     */
    User findByUsername(@Param("username") String username);
    
    /**
     * 根据邮箱查询用户
     */
    User findByEmail(@Param("email") String email);
    
    /**
     * 根据手机号查询用户
     */
    User findByPhone(@Param("phone") String phone);
}


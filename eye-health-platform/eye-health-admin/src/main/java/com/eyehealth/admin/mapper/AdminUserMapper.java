package com.eyehealth.admin.mapper;

import com.eyehealth.admin.entity.AdminUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理员用户Mapper
 */
@Mapper
public interface AdminUserMapper {
    
    /**
     * 根据ID查询管理员
     */
    AdminUser selectById(Long id);
    
    /**
     * 根据用户名查询管理员
     */
    AdminUser selectByUsername(String username);
    
    /**
     * 插入管理员
     */
    int insert(AdminUser user);
    
    /**
     * 更新管理员
     */
    int updateById(AdminUser user);
    
    /**
     * 根据钱包地址查询管理员
     */
    AdminUser selectByWalletAddress(String walletAddress);
}


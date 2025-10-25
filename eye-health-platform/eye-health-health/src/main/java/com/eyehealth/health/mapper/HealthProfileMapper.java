package com.eyehealth.health.mapper;

import com.eyehealth.health.entity.HealthProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 健康档案Mapper接口
 */
@Mapper
public interface HealthProfileMapper {
    
    /**
     * 插入健康档案
     */
    int insert(HealthProfile healthProfile);
    
    /**
     * 根据ID查询健康档案
     */
    HealthProfile selectById(@Param("id") Long id);
    
    /**
     * 根据ID更新健康档案
     */
    int updateById(HealthProfile healthProfile);
    
    /**
     * 根据ID删除健康档案
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 根据用户ID查询健康档案列表
     */
    List<HealthProfile> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 获取健康档案统计
     */
    Map<String, Object> getHealthStats(@Param("userId") Long userId);
    
    /**
     * 获取健康趋势数据
     */
    List<Map<String, Object>> getHealthTrends(@Param("userId") Long userId, @Param("days") Integer days);
}


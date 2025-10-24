package com.eyehealth.health.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eyehealth.health.entity.HealthProfile;
import org.apache.ibatis.annotations.Mapper;

/**
 * 健康档案Mapper接口
 */
@Mapper
public interface HealthProfileMapper extends BaseMapper<HealthProfile> {
    
}


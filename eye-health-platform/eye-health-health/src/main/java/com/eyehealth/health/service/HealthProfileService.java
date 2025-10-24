package com.eyehealth.health.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eyehealth.health.entity.HealthProfile;
import com.eyehealth.health.vo.HealthProfileVO;

import java.util.List;

/**
 * 健康档案服务接口
 */
public interface HealthProfileService extends IService<HealthProfile> {
    
    /**
     * 创建健康档案
     */
    HealthProfileVO createProfile(Long userId, HealthProfileVO profileVO);
    
    /**
     * 获取用户健康档案列表
     */
    List<HealthProfileVO> getUserProfiles(Long userId);
    
    /**
     * 获取健康档案详情
     */
    HealthProfileVO getProfileDetail(Long profileId);
    
    /**
     * 更新健康档案
     */
    HealthProfileVO updateProfile(Long profileId, HealthProfileVO profileVO);
    
    /**
     * 删除健康档案
     */
    void deleteProfile(Long profileId);
}


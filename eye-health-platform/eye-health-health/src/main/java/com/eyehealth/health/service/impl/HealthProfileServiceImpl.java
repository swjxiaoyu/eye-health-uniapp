package com.eyehealth.health.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.eyehealth.health.entity.HealthProfile;
import com.eyehealth.health.mapper.HealthProfileMapper;
import com.eyehealth.health.service.HealthProfileService;
import com.eyehealth.health.vo.HealthProfileVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 健康档案服务实现类
 */
@Service
public class HealthProfileServiceImpl implements HealthProfileService {
    
    @Autowired
    private HealthProfileMapper healthProfileMapper;
    
    @Override
    public HealthProfileVO createProfile(Long userId, HealthProfileVO profileVO) {
        HealthProfile profile = new HealthProfile();
        BeanUtil.copyProperties(profileVO, profile);
        profile.setUserId(userId);
        profile.setCreatedTime(LocalDateTime.now());
        profile.setUpdatedTime(LocalDateTime.now());
        healthProfileMapper.insert(profile);
        return convertToVO(profile);
    }
    
    @Override
    public List<HealthProfileVO> getUserProfiles(Long userId) {
        List<HealthProfile> profiles = healthProfileMapper.selectByUserId(userId);
        return profiles.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    @Override
    public HealthProfileVO getProfileDetail(Long profileId) {
        HealthProfile profile = healthProfileMapper.selectById(profileId);
        return profile != null ? convertToVO(profile) : null;
    }
    
    @Override
    public HealthProfileVO updateProfile(Long profileId, HealthProfileVO profileVO) {
        HealthProfile profile = healthProfileMapper.selectById(profileId);
        if (profile != null) {
            BeanUtil.copyProperties(profileVO, profile);
            profile.setUpdatedTime(LocalDateTime.now());
            healthProfileMapper.updateById(profile);
            return convertToVO(profile);
        }
        return null;
    }
    
    @Override
    public void deleteProfile(Long profileId) {
        healthProfileMapper.deleteById(profileId);
    }
    
    @Override
    public Map<String, Object> getHealthStats(Long userId) {
        Map<String, Object> stats = healthProfileMapper.getHealthStats(userId);
        
        // 如果没有数据，返回默认值
        if (stats == null || stats.isEmpty()) {
            return Map.of(
                "totalRecords", 0,
                "thisMonth", 0,
                "avgScore", 8.0,
                "continuousDays", 0
            );
        }
        
        // 确保所有字段都有值
        stats.putIfAbsent("totalRecords", 0);
        stats.putIfAbsent("thisMonth", 0);
        stats.putIfAbsent("avgScore", 8.0);
        stats.putIfAbsent("continuousDays", 0);
        
        return stats;
    }
    
    @Override
    public List<Map<String, Object>> getHealthTrends(Long userId, Integer days) {
        return healthProfileMapper.getHealthTrends(userId, days);
    }
    
    /**
     * 转换为VO
     */
    private HealthProfileVO convertToVO(HealthProfile profile) {
        HealthProfileVO profileVO = new HealthProfileVO();
        BeanUtil.copyProperties(profile, profileVO);
        
        // 格式化时间
        if (profile.getCreatedTime() != null) {
            profileVO.setCreatedTime(profile.getCreatedTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        
        return profileVO;
    }
}


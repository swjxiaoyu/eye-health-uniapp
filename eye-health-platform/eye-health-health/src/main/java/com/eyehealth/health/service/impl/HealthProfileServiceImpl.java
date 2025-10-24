package com.eyehealth.health.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eyehealth.health.entity.HealthProfile;
import com.eyehealth.health.mapper.HealthProfileMapper;
import com.eyehealth.health.service.HealthProfileService;
import com.eyehealth.health.vo.HealthProfileVO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 健康档案服务实现类
 */
@Service
public class HealthProfileServiceImpl extends ServiceImpl<HealthProfileMapper, HealthProfile> implements HealthProfileService {
    
    @Override
    public HealthProfileVO createProfile(Long userId, HealthProfileVO profileVO) {
        HealthProfile profile = new HealthProfile();
        BeanUtil.copyProperties(profileVO, profile);
        profile.setUserId(userId);
        save(profile);
        return convertToVO(profile);
    }
    
    @Override
    public List<HealthProfileVO> getUserProfiles(Long userId) {
        LambdaQueryWrapper<HealthProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HealthProfile::getUserId, userId);
        List<HealthProfile> profiles = list(wrapper);
        return profiles.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    @Override
    public HealthProfileVO getProfileDetail(Long profileId) {
        HealthProfile profile = getById(profileId);
        return profile != null ? convertToVO(profile) : null;
    }
    
    @Override
    public HealthProfileVO updateProfile(Long profileId, HealthProfileVO profileVO) {
        HealthProfile profile = getById(profileId);
        if (profile != null) {
            BeanUtil.copyProperties(profileVO, profile);
            updateById(profile);
            return convertToVO(profile);
        }
        return null;
    }
    
    @Override
    public void deleteProfile(Long profileId) {
        removeById(profileId);
    }
    
    /**
     * 转换为VO
     */
    private HealthProfileVO convertToVO(HealthProfile profile) {
        HealthProfileVO profileVO = new HealthProfileVO();
        BeanUtil.copyProperties(profile, profileVO);
        return profileVO;
    }
}


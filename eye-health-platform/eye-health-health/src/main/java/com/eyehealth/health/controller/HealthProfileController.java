package com.eyehealth.health.controller;

import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.health.service.HealthProfileService;
import com.eyehealth.health.vo.HealthProfileVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 健康档案控制器
 */
@RestController
@RequestMapping("/health")
public class HealthProfileController {
    
    @Autowired
    private HealthProfileService healthProfileService;
    
    /**
     * 创建健康档案
     */
    @PostMapping("/profile")
    public ResultVO<HealthProfileVO> createProfile(@RequestHeader("userId") Long userId,
                                                   @RequestBody HealthProfileVO profileVO) {
        HealthProfileVO result = healthProfileService.createProfile(userId, profileVO);
        return ResultVO.success("健康档案创建成功", result);
    }
    
    /**
     * 获取用户健康档案列表
     */
    @GetMapping("/profiles")
    public ResultVO<List<HealthProfileVO>> getUserProfiles(@RequestHeader("userId") Long userId) {
        List<HealthProfileVO> profiles = healthProfileService.getUserProfiles(userId);
        return ResultVO.success(profiles);
    }
    
    /**
     * 获取健康档案详情
     */
    @GetMapping("/profile/{profileId}")
    public ResultVO<HealthProfileVO> getProfileDetail(@PathVariable Long profileId) {
        HealthProfileVO profile = healthProfileService.getProfileDetail(profileId);
        return ResultVO.success(profile);
    }
    
    /**
     * 更新健康档案
     */
    @PutMapping("/profile/{profileId}")
    public ResultVO<HealthProfileVO> updateProfile(@PathVariable Long profileId,
                                                  @RequestBody HealthProfileVO profileVO) {
        HealthProfileVO result = healthProfileService.updateProfile(profileId, profileVO);
        return ResultVO.success("健康档案更新成功", result);
    }
    
    /**
     * 删除健康档案
     */
    @DeleteMapping("/profile/{profileId}")
    public ResultVO<Void> deleteProfile(@PathVariable Long profileId) {
        healthProfileService.deleteProfile(profileId);
        return ResultVO.success("健康档案删除成功");
    }
}


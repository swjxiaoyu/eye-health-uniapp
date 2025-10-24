package com.eyehealth.health.controller;

import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.health.service.HealthProfileService;
import com.eyehealth.health.vo.HealthProfileVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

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
    public ResultVO<HealthProfileVO> createProfile(@RequestHeader(value = "userId", required = false) Long userId,
                                                   @RequestBody HealthProfileVO profileVO) {
        // 如果没有传递userId，使用默认值1L进行测试
        Long actualUserId = userId != null ? userId : 1L;
        HealthProfileVO result = healthProfileService.createProfile(actualUserId, profileVO);
        return ResultVO.success("健康档案创建成功", result);
    }
    
    /**
     * 获取用户健康档案列表
     */
    @GetMapping("/profiles")
    public ResultVO<List<HealthProfileVO>> getUserProfiles(@RequestHeader(value = "userId", required = false) Long userId) {
        // 如果没有传递userId，使用默认值1L进行测试
        Long actualUserId = userId != null ? userId : 1L;
        List<HealthProfileVO> profiles = healthProfileService.getUserProfiles(actualUserId);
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
    
    /**
     * 获取健康档案统计
     */
    @GetMapping("/stats")
    public ResultVO<Map<String, Object>> getHealthStats(@RequestHeader(value = "userId", required = false) Long userId) {
        // 如果没有传递userId，使用默认值1L进行测试
        Long actualUserId = userId != null ? userId : 1L;
        Map<String, Object> stats = healthProfileService.getHealthStats(actualUserId);
        return ResultVO.success(stats);
    }
}


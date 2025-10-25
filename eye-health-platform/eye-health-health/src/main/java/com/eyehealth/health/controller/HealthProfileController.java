package com.eyehealth.health.controller;

import com.eyehealth.common.context.UserContext;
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
    public ResultVO<HealthProfileVO> createProfile(@RequestBody HealthProfileVO profileVO) {
        // 从ThreadLocal中获取用户ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        HealthProfileVO result = healthProfileService.createProfile(userId, profileVO);
        return ResultVO.success("健康档案创建成功", result);
    }
    
    /**
     * 获取用户健康档案列表
     */
    @GetMapping("/profiles")
    public ResultVO<List<HealthProfileVO>> getUserProfiles() {
        // 从ThreadLocal中获取用户ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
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
    
    /**
     * 获取健康档案统计
     */
    @GetMapping("/stats")
    public ResultVO<Map<String, Object>> getHealthStats() {
        // 从ThreadLocal中获取用户ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        Map<String, Object> stats = healthProfileService.getHealthStats(userId);
        return ResultVO.success(stats);
    }
    
    /**
     * 获取健康趋势数据
     */
    @GetMapping("/trends")
    public ResultVO<List<Map<String, Object>>> getHealthTrends(@RequestParam(defaultValue = "30") Integer days) {
        // 从ThreadLocal中获取用户ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        List<Map<String, Object>> trends = healthProfileService.getHealthTrends(userId, days);
        return ResultVO.success(trends);
    }
}


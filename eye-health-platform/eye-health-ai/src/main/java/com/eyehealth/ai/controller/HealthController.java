package com.eyehealth.ai.controller;

import com.eyehealth.common.context.UserContext;
import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.ai.entity.EyeHealthRecord;
import com.eyehealth.ai.service.EyeHealthRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 健康档案控制器
 */
@RestController
@RequestMapping("/health")
public class HealthController {
    
    @Autowired
    private EyeHealthRecordService eyeHealthRecordService;
    
    /**
     * 获取区块链健康记录列表
     */
    @GetMapping("/blockchain/records")
    public ResultVO<List<EyeHealthRecord>> getBlockchainHealthRecords() {
        try {
            Long userId = UserContext.getUserId();
            if (userId == null) {
                // 如果没有登录，返回空列表
                return ResultVO.success(List.of());
            }
            
            // 根据用户ID查询健康记录
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<EyeHealthRecord> queryWrapper = 
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
            queryWrapper.eq(EyeHealthRecord::getUserId, userId)
                    .orderByDesc(EyeHealthRecord::getRecordTime);
            List<EyeHealthRecord> records = eyeHealthRecordService.list(queryWrapper);
            
            return ResultVO.success(records);
        } catch (Exception e) {
            System.err.println("获取区块链健康记录失败: " + e.getMessage());
            e.printStackTrace();
            return ResultVO.error("获取健康记录失败: " + e.getMessage());
        }
    }
    
    /**
     * 添加区块链健康记录
     */
    @PostMapping("/blockchain/record")
    public ResultVO<EyeHealthRecord> addBlockchainHealthRecord(@RequestBody EyeHealthRecord record) {
        try {
            Long userId = UserContext.getUserId();
            if (userId == null) {
                return ResultVO.error("未登录或登录已过期");
            }
            
            record.setUserId(userId);
            if (record.getRecordTime() == null) {
                record.setRecordTime(java.time.LocalDateTime.now());
            }
            
            eyeHealthRecordService.save(record);
            
            return ResultVO.success("保存成功", record);
        } catch (Exception e) {
            System.err.println("保存区块链健康记录失败: " + e.getMessage());
            e.printStackTrace();
            return ResultVO.error("保存健康记录失败: " + e.getMessage());
        }
    }
}


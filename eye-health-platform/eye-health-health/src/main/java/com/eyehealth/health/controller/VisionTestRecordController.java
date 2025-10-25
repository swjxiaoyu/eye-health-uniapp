package com.eyehealth.health.controller;

import com.eyehealth.common.context.UserContext;
import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.health.entity.VisionTestRecord;
import com.eyehealth.health.service.VisionTestRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 视力检测记录控制器
 */
@RestController
@RequestMapping("/health/vision-test")
public class VisionTestRecordController {
    
    @Autowired
    private VisionTestRecordService visionTestRecordService;
    
    /**
     * 添加视力检测记录
     */
    @PostMapping
    public ResultVO<Void> addVisionTestRecord(@RequestBody VisionTestRecord record) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        visionTestRecordService.addVisionTestRecord(userId, record);
        return ResultVO.success("视力检测记录添加成功");
    }
    
    /**
     * 获取用户视力检测记录列表
     */
    @GetMapping("/list")
    public ResultVO<List<VisionTestRecord>> getVisionTestRecords() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        List<VisionTestRecord> records = visionTestRecordService.getVisionTestRecordsByUserId(userId);
        return ResultVO.success(records);
    }
    
    /**
     * 根据健康档案ID获取视力检测记录列表
     */
    @GetMapping("/profile/{profileId}")
    public ResultVO<List<VisionTestRecord>> getVisionTestRecordsByProfileId(@PathVariable Long profileId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        List<VisionTestRecord> records = visionTestRecordService.getVisionTestRecordsByProfileId(profileId);
        return ResultVO.success(records);
    }
    
    /**
     * 更新视力检测记录
     */
    @PutMapping("/{id}")
    public ResultVO<Void> updateVisionTestRecord(@PathVariable Long id, @RequestBody VisionTestRecord record) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        record.setId(id);
        visionTestRecordService.updateVisionTestRecord(record);
        return ResultVO.success("视力检测记录更新成功");
    }
    
    /**
     * 删除视力检测记录
     */
    @DeleteMapping("/{id}")
    public ResultVO<Void> deleteVisionTestRecord(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        visionTestRecordService.deleteVisionTestRecord(id);
        return ResultVO.success("视力检测记录删除成功");
    }
    
    /**
     * 获取用户视力检测记录数量
     */
    @GetMapping("/count")
    public ResultVO<Integer> getVisionTestRecordCount() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        int count = visionTestRecordService.getVisionTestRecordCount(userId);
        return ResultVO.success(count);
    }
}

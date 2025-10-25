package com.eyehealth.health.service;

import com.eyehealth.health.entity.VisionTestRecord;

import java.util.List;

/**
 * 视力检测记录服务接口
 */
public interface VisionTestRecordService {
    
    /**
     * 添加视力检测记录
     */
    void addVisionTestRecord(Long userId, VisionTestRecord record);
    
    /**
     * 根据用户ID获取视力检测记录列表
     */
    List<VisionTestRecord> getVisionTestRecordsByUserId(Long userId);
    
    /**
     * 根据健康档案ID获取视力检测记录列表
     */
    List<VisionTestRecord> getVisionTestRecordsByProfileId(Long profileId);
    
    /**
     * 更新视力检测记录
     */
    void updateVisionTestRecord(VisionTestRecord record);
    
    /**
     * 删除视力检测记录
     */
    void deleteVisionTestRecord(Long id);
    
    /**
     * 根据用户ID统计视力检测记录数量
     */
    int getVisionTestRecordCount(Long userId);
}

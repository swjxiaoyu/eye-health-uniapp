package com.eyehealth.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eyehealth.ai.entity.EyeScanRecord;

import java.util.List;

/**
 * 眼睛扫描记录服务接口
 */
public interface EyeScanRecordService extends IService<EyeScanRecord> {
    
    /**
     * 扫描眼睛并分析
     */
    EyeScanRecord scanAndAnalyze(Long userId, String imageUrl);
    
    /**
     * 获取用户的扫描记录列表
     */
    List<EyeScanRecord> getUserScanRecords(Long userId);
    
    /**
     * 根据ID获取扫描记录详情
     */
    EyeScanRecord getScanRecordById(Long id);
}



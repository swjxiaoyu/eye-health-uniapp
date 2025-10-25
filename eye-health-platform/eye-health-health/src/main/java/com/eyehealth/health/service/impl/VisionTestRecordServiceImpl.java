package com.eyehealth.health.service.impl;

import com.eyehealth.health.entity.VisionTestRecord;
import com.eyehealth.health.mapper.VisionTestRecordMapper;
import com.eyehealth.health.service.VisionTestRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 视力检测记录服务实现类
 */
@Service
public class VisionTestRecordServiceImpl implements VisionTestRecordService {
    
    @Autowired
    private VisionTestRecordMapper visionTestRecordMapper;
    
    @Override
    @Transactional
    public void addVisionTestRecord(Long userId, VisionTestRecord record) {
        record.setUserId(userId);
        record.setCreatedTime(LocalDateTime.now());
        record.setTestTime(record.getTestTime() != null ? record.getTestTime() : LocalDateTime.now());
        visionTestRecordMapper.insert(record);
    }
    
    @Override
    public List<VisionTestRecord> getVisionTestRecordsByUserId(Long userId) {
        return visionTestRecordMapper.selectByUserId(userId);
    }
    
    @Override
    public List<VisionTestRecord> getVisionTestRecordsByProfileId(Long profileId) {
        return visionTestRecordMapper.selectByProfileId(profileId);
    }
    
    @Override
    public void updateVisionTestRecord(VisionTestRecord record) {
        visionTestRecordMapper.updateById(record);
    }
    
    @Override
    public void deleteVisionTestRecord(Long id) {
        visionTestRecordMapper.deleteById(id);
    }
    
    @Override
    public int getVisionTestRecordCount(Long userId) {
        return visionTestRecordMapper.countByUserId(userId);
    }
}

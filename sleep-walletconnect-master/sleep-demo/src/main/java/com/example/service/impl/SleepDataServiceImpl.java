package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.entity.SleepData;
import com.example.mapper.SleepDataMapper;
import com.example.service.SleepDataService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 睡眠数据服务实现类
 */
@Service
public class SleepDataServiceImpl extends ServiceImpl<SleepDataMapper, SleepData> implements SleepDataService {
    
    @Override
    public List<SleepData> getUserSleepHistory(String userAddress) {
        LambdaQueryWrapper<SleepData> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SleepData::getUserAddress, userAddress.toLowerCase())
                   .orderByDesc(SleepData::getCreatedAt);
        return list(queryWrapper);
    }
    
    @Override
    public List<SleepData> getRecentSleepData(String userAddress, int days) {
        LambdaQueryWrapper<SleepData> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SleepData::getUserAddress, userAddress.toLowerCase())
                   .ge(SleepData::getCreatedAt, LocalDateTime.now().minusDays(days))
                   .orderByDesc(SleepData::getCreatedAt);
        return list(queryWrapper);
    }
    
    @Override
    public Double getTotalSleepDuration(String userAddress) {
        LambdaQueryWrapper<SleepData> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SleepData::getUserAddress, userAddress.toLowerCase());
        List<SleepData> list = list(queryWrapper);
        return list.stream().mapToDouble(s -> s.getSleepDuration() != null ? s.getSleepDuration() : 0.0).sum();
    }
    
    @Override
    public Double getAverageSleepQuality(String userAddress) {
        LambdaQueryWrapper<SleepData> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SleepData::getUserAddress, userAddress.toLowerCase());
        List<SleepData> list = list(queryWrapper);
        return list.stream().mapToDouble(s -> s.getSleepQualityScore() != null ? s.getSleepQualityScore() : 0.0).average().orElse(0.0);
    }
}

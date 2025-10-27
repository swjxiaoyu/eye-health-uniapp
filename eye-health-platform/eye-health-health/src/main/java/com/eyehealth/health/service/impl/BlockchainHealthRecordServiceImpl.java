package com.eyehealth.health.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.eyehealth.health.entity.BlockchainHealthRecord;
import com.eyehealth.health.mapper.BlockchainHealthRecordMapper;
import com.eyehealth.health.service.BlockchainHealthRecordService;
import com.eyehealth.health.vo.BlockchainHealthRecordVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 区块链健康记录服务实现类
 */
@Service
public class BlockchainHealthRecordServiceImpl implements BlockchainHealthRecordService {
    
    @Autowired
    private BlockchainHealthRecordMapper blockchainHealthRecordMapper;
    
    @Override
    public BlockchainHealthRecordVO addRecord(Long userId, BlockchainHealthRecordVO recordVO) {
        BlockchainHealthRecord record = new BlockchainHealthRecord();
        BeanUtil.copyProperties(recordVO, record);
        record.setUserId(userId);
        record.setCreatedTime(LocalDateTime.now());
        record.setUpdatedTime(LocalDateTime.now());
        blockchainHealthRecordMapper.insert(record);
        return convertToVO(record);
    }
    
    @Override
    public List<BlockchainHealthRecordVO> getRecordsByUserId(Long userId) {
        List<BlockchainHealthRecord> records = blockchainHealthRecordMapper.selectByUserId(userId);
        return records.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    @Override
    public BlockchainHealthRecordVO getRecordById(Long recordId) {
        BlockchainHealthRecord record = blockchainHealthRecordMapper.selectById(recordId);
        return record != null ? convertToVO(record) : null;
    }
    
    @Override
    public BlockchainHealthRecordVO getRecordByTransactionHash(String transactionHash) {
        BlockchainHealthRecord record = blockchainHealthRecordMapper.selectByTransactionHash(transactionHash);
        return record != null ? convertToVO(record) : null;
    }
    
    @Override
    public boolean deleteRecord(Long recordId) {
        int result = blockchainHealthRecordMapper.deleteById(recordId);
        return result > 0;
    }
    
    /**
     * 实体转VO
     */
    private BlockchainHealthRecordVO convertToVO(BlockchainHealthRecord record) {
        BlockchainHealthRecordVO vo = new BlockchainHealthRecordVO();
        BeanUtil.copyProperties(record, vo);
        return vo;
    }
}


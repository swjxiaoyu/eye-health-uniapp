package com.eyehealth.health.service;

import com.eyehealth.health.vo.BlockchainHealthRecordVO;

import java.util.List;

/**
 * 区块链健康记录服务接口
 */
public interface BlockchainHealthRecordService {
    
    /**
     * 添加区块链健康记录
     */
    BlockchainHealthRecordVO addRecord(Long userId, BlockchainHealthRecordVO recordVO);
    
    /**
     * 根据用户ID获取记录列表
     */
    List<BlockchainHealthRecordVO> getRecordsByUserId(Long userId);
    
    /**
     * 根据ID获取记录详情
     */
    BlockchainHealthRecordVO getRecordById(Long recordId);
    
    /**
     * 根据交易哈希获取记录
     */
    BlockchainHealthRecordVO getRecordByTransactionHash(String transactionHash);
    
    /**
     * 删除记录（软删除）
     */
    boolean deleteRecord(Long recordId);
}


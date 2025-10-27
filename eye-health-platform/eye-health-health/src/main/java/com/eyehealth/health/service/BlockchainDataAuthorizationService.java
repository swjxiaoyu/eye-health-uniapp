package com.eyehealth.health.service;

import com.eyehealth.health.vo.BlockchainDataAuthorizationVO;

import java.util.List;

/**
 * 区块链数据授权服务接口
 */
public interface BlockchainDataAuthorizationService {
    
    /**
     * 添加授权记录
     */
    BlockchainDataAuthorizationVO addAuthorization(Long userId, BlockchainDataAuthorizationVO authorizationVO);
    
    /**
     * 根据用户ID获取授权列表
     */
    List<BlockchainDataAuthorizationVO> getAuthorizationsByOwnerId(Long ownerId);
    
    /**
     * 撤销授权
     */
    boolean revokeAuthorization(String authorizedAddress, String transactionHash);
    
    /**
     * 根据授权记录ID获取详情
     */
    BlockchainDataAuthorizationVO getAuthorizationById(Long id);
    
    /**
     * 根据被授权地址查询授权记录
     */
    List<BlockchainDataAuthorizationVO> getAuthorizationsByAuthorizedAddress(String authorizedAddress);
}


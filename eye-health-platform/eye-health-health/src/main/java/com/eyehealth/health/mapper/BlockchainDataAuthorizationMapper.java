package com.eyehealth.health.mapper;

import com.eyehealth.health.entity.BlockchainDataAuthorization;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 区块链数据授权Mapper接口
 */
@Mapper
public interface BlockchainDataAuthorizationMapper {
    
    /**
     * 插入授权记录
     */
    int insert(BlockchainDataAuthorization authorization);
    
    /**
     * 根据ID查询授权记录
     */
    BlockchainDataAuthorization selectById(@Param("id") Long id);
    
    /**
     * 根据所有者用户ID查询授权列表
     */
    List<BlockchainDataAuthorization> selectByOwnerId(@Param("ownerId") Long ownerId);
    
    /**
     * 根据被授权地址查询授权记录
     */
    List<BlockchainDataAuthorization> selectByAuthorizedAddress(@Param("authorizedAddress") String authorizedAddress);
    
    /**
     * 根据交易哈希查询授权记录
     */
    BlockchainDataAuthorization selectByTransactionHash(@Param("transactionHash") String transactionHash);
    
    /**
     * 更新授权状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    /**
     * 更新授权记录
     */
    int updateById(BlockchainDataAuthorization authorization);
    
    /**
     * 根据ID删除授权记录（软删除）
     */
    int deleteById(@Param("id") Long id);
}


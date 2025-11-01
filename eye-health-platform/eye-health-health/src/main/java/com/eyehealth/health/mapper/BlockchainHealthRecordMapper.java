package com.eyehealth.health.mapper;

import com.eyehealth.health.entity.BlockchainHealthRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 区块链健康记录Mapper接口
 */
@Mapper
public interface BlockchainHealthRecordMapper {
    
    /**
     * 插入区块链健康记录
     */
    int insert(BlockchainHealthRecord record);
    
    /**
     * 根据ID查询记录
     */
    BlockchainHealthRecord selectById(@Param("id") Long id);
    
    /**
     * 根据用户ID查询记录列表
     */
    List<BlockchainHealthRecord> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 根据钱包地址查询记录列表
     */
    List<BlockchainHealthRecord> selectByWalletAddress(@Param("walletAddress") String walletAddress);
    
    /**
     * 根据交易哈希查询记录
     */
    BlockchainHealthRecord selectByTransactionHash(@Param("transactionHash") String transactionHash);
    
    /**
     * 根据ID更新记录
     */
    int updateById(BlockchainHealthRecord record);
    
    /**
     * 根据ID删除记录（软删除）
     */
    int deleteById(@Param("id") Long id);

	/**
	 * 管理端列表查询：可按类型过滤并分页
	 */
	List<BlockchainHealthRecord> selectList(@Param("type") String type,
	                                       @Param("keyword") String keyword,
	                                       @Param("offset") Integer offset,
	                                       @Param("size") Integer size);

	/**
	 * 管理端列表总数
	 */
	int count(@Param("type") String type, @Param("keyword") String keyword);
	
	/**
	 * 今日新增健康档案数
	 */
	int countTodayRecords();
}


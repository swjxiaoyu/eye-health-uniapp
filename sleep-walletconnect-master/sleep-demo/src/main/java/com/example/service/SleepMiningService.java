package com.example.service;

import com.example.entity.SleepData;
import com.example.entity.TokenBalance;
import com.example.entity.StakeTransaction;
import com.example.entity.BurnTransaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class SleepMiningService {
    
    private static final Logger logger = LoggerFactory.getLogger(SleepMiningService.class);
    
    @Autowired
    private SleepDataService sleepDataService;
    
    @Autowired
    private TokenBalanceService tokenBalanceService;
    
    
    @Autowired
    private StakeTransactionService stakeTransactionService;
    
    @Autowired
    private BurnTransactionService burnTransactionService;
    
    /**
     * 计算睡眠积分
     * 基于睡眠质量、时长等因素计算用户应获得的积分
     * 满分标准(8h+100分+2h深睡+1.5h REM+0次醒来) = 50积分
     */
    public BigInteger calculateSleepPoints(SleepData sleepData) {
        // 基础积分：每1小时睡眠 = 3积分
        double sleepDurationHours = sleepData.getSleepDuration() != null ? sleepData.getSleepDuration() : 0.0;
        BigInteger basePoints = BigInteger.valueOf((long) (sleepDurationHours * 3));
        
        // 质量奖励：睡眠质量评分 * 0.2 (100分 = 20积分)
        int qualityScore = sleepData.getSleepQualityScore() != null ? 
            Math.max(1, Math.min(100, sleepData.getSleepQualityScore())) : 1;
        BigInteger qualityBonus = BigInteger.valueOf((long) (qualityScore * 0.2));
        
        // 深睡奖励：每1小时深睡 = 2积分
        double deepSleepHours = sleepData.getDeepSleepDuration() != null ? sleepData.getDeepSleepDuration() : 0.0;
        BigInteger deepSleepBonus = BigInteger.valueOf((long) (deepSleepHours * 2));
        
        // REM睡眠奖励：每1小时REM = 1积分
        double remSleepHours = sleepData.getRemSleepDuration() != null ? sleepData.getRemSleepDuration() : 0.0;
        BigInteger remSleepBonus = BigInteger.valueOf((long) (remSleepHours * 1));
        
        // 连续睡眠奖励：无夜间醒来 = 3积分
        int awakeTimes = sleepData.getAwakeTimes() != null ? sleepData.getAwakeTimes() : 0;
        BigInteger continuousBonus = awakeTimes == 0 ? 
            BigInteger.valueOf(3) : BigInteger.ZERO;
        
        // 计算总积分
        BigInteger totalPoints = basePoints
            .add(qualityBonus)
            .add(deepSleepBonus)
            .add(remSleepBonus)
            .add(continuousBonus);
        
        // 应用50个代币的上限
        BigInteger maxTokens = BigInteger.valueOf(50);
        BigInteger finalPoints = totalPoints.min(maxTokens);
        
        logger.info("用户 {} 睡眠积分计算: 基础={}, 质量={}, 深睡={}, REM={}, 连续={}, 原始总计={}, 最终={}",
            sleepData.getUserAddress(), basePoints, qualityBonus, deepSleepBonus, 
            remSleepBonus, continuousBonus, totalPoints, finalPoints);
        
        return finalPoints;
    }
    
    /**
     * 保存用户直接挖矿的睡眠数据（不调用智能合约）
     */
    @Transactional
    public SleepData saveSleepData(SleepData sleepData) {
        try {
            // 验证用户地址
            if (sleepData.getUserAddress() == null || sleepData.getUserAddress().trim().isEmpty()) {
                throw new IllegalArgumentException("用户地址不能为空");
            }
            
            // 标准化用户地址
            String normalizedAddress = sleepData.getUserAddress().toLowerCase();
            sleepData.setUserAddress(normalizedAddress);
            
            // 如果已经有积分数据，直接使用；否则计算积分
            if (sleepData.getPointsEarned() == null) {
                BigInteger points = calculateSleepPoints(sleepData);
                sleepData.setPointsEarned(points);
            }
            
            // 保存睡眠数据
            sleepDataService.save(sleepData);
            
            // 更新用户代币余额
            BigDecimal pointsDecimal = new BigDecimal(sleepData.getPointsEarned());
            tokenBalanceService.updateUserTokenBalance(normalizedAddress, pointsDecimal);
            
            logger.info("用户直接挖矿数据保存完成: 用户={}, 积分={}, 交易哈希={}", 
                sleepData.getUserAddress(), sleepData.getPointsEarned(), sleepData.getTransactionHash());
            
            return sleepData;
            
        } catch (Exception e) {
            logger.error("保存用户直接挖矿数据失败", e);
            throw new RuntimeException("保存睡眠数据失败", e);
        }
    }
    @Transactional
    public SleepData processSleepData(SleepData sleepData) {
        try {
            // 标准化用户地址
            String normalizedAddress = sleepData.getUserAddress().toLowerCase();
            sleepData.setUserAddress(normalizedAddress);
            
            // 计算积分
            BigInteger points = calculateSleepPoints(sleepData);
            sleepData.setPointsEarned(points);
            
            // 保存睡眠数据
            sleepDataService.save(sleepData);
            SleepData savedSleepData = sleepData;
            
            // 更新用户代币余额
            BigDecimal pointsDecimal = new BigDecimal(points);
            tokenBalanceService.updateUserTokenBalance(normalizedAddress, pointsDecimal);
            
            // 混合开发模式：后端不再直接调用智能合约
            // 智能合约调用由前端MetaMask处理，后端只保存数据
            logger.info("混合开发模式：智能合约调用由前端MetaMask处理");
            
            logger.info("睡眠数据处理完成: 用户={}, 积分={}", 
                sleepData.getUserAddress(), points);
            
            return savedSleepData;
            
        } catch (Exception e) {
            logger.error("处理睡眠数据失败", e);
            throw new RuntimeException("处理睡眠数据失败", e);
        }
    }
    
    /**
     * 更新用户代币余额
     */
    @Transactional
    public void updateUserTokenBalance(String userAddress, BigInteger points) {
        // 标准化地址为小写
        String normalizedAddress = userAddress.toLowerCase();
        
        // 将 BigInteger 转换为 BigDecimal
        BigDecimal pointsDecimal = new BigDecimal(points);
        boolean success = tokenBalanceService.updateUserTokenBalance(normalizedAddress, pointsDecimal);
        if (success) {
            logger.info("用户 {} 代币余额更新: +{} 积分", normalizedAddress, points);
        } else {
            logger.warn("用户 {} 代币余额更新失败", normalizedAddress);
        }
    }
    
    /**
     * 模拟区块链交易（实际项目中会调用真实的智能合约）
     */
    private String simulateBlockchainTransaction(String userAddress, BigInteger points) {
        // 这里模拟一个交易哈希，实际项目中会调用智能合约
        String timestamp = String.valueOf(System.currentTimeMillis());
        return "0x" + userAddress.substring(2, 8) + timestamp + points.toString(16);
    }
    
    /**
     * 获取用户睡眠历史
     */
    public List<SleepData> getUserSleepHistory(String userAddress) {
        // 标准化地址为小写
        String normalizedAddress = userAddress.toLowerCase();
        return sleepDataService.getUserSleepHistory(normalizedAddress);
    }
    
    /**
     * 获取用户代币余额
     * 注意：数据库余额直接对应链上余额，无需手动减去销毁的代币
     * 因为智能合约的burnTokens方法已经通过_burn函数从用户余额中减去了代币
     */
    public TokenBalance getUserTokenBalance(String userAddress) {
        try {
            // 标准化地址为小写
            String normalizedAddress = userAddress.toLowerCase();
            
            // 直接获取数据库中的余额（已经与链上同步）
            TokenBalance balance = tokenBalanceService.getUserTokenBalance(normalizedAddress);
            
            logger.info("获取用户 {} 代币余额: 总余额={}, 可用余额={}, 质押余额={}", 
                normalizedAddress, balance.getTotalBalance(), balance.getAvailableBalance(), balance.getStakedBalance());
            
            return balance;
        } catch (Exception e) {
            logger.error("获取用户代币余额失败: {}", e.getMessage(), e);
            // 返回默认余额
            TokenBalance defaultBalance = new TokenBalance();
            defaultBalance.setUserAddress(userAddress.toLowerCase());
            defaultBalance.setTotalBalance(BigDecimal.ZERO);
            defaultBalance.setAvailableBalance(BigDecimal.ZERO);
            defaultBalance.setStakedBalance(BigDecimal.ZERO);
            defaultBalance.setTotalEarned(BigDecimal.ZERO);
            return defaultBalance;
        }
    }
    
    /**
     * 质押代币
     */
    @Transactional
    public Map<String, Object> stakeTokens(String userAddress, BigInteger amount, String privateKey) {
        try {
            // 标准化用户地址为小写
            String normalizedAddress = userAddress.toLowerCase();
            
            // 获取用户余额记录（如果不存在会自动创建）
            TokenBalance balance = tokenBalanceService.getUserTokenBalance(normalizedAddress);
            
            // 将 BigInteger 转换为 BigDecimal
            BigDecimal amountDecimal = new BigDecimal(amount);
            
            if (balance.getAvailableBalance().compareTo(amountDecimal) < 0) {
                logger.warn("用户 {} 可用余额不足，无法质押", normalizedAddress);
                return Map.of("success", false, "message", "可用余额不足");
            }
            
            // 混合开发模式：质押操作由前端MetaMask处理
            // 这里只记录本地质押状态，实际智能合约调用由前端完成
            String transactionHash = "PENDING_FRONTEND_CALL"; // 占位符，实际由前端提供
            logger.info("混合开发模式：质押操作由前端MetaMask处理");
            
            // 更新本地余额
            boolean updateResult = tokenBalanceService.stakeTokens(normalizedAddress, amountDecimal);
            if (!updateResult) {
                logger.error("更新本地余额失败");
                return Map.of("success", false, "message", "更新本地余额失败");
            }
            
            // 保存质押交易记录
            StakeTransaction stakeTransaction = new StakeTransaction();
            stakeTransaction.setUserAddress(normalizedAddress);
            stakeTransaction.setTransactionType("STAKE");
            stakeTransaction.setAmount(new java.math.BigDecimal(amount.toString()));
            stakeTransaction.setTransactionHash(transactionHash);
            stakeTransaction.setStatus("CONFIRMED");
            stakeTransaction.setCreatedAt(LocalDateTime.now());
            stakeTransaction.setUpdatedAt(LocalDateTime.now());
            
            stakeTransactionService.saveStakeTransaction(stakeTransaction);
            
            logger.info("用户 {} 质押代币成功: {} 积分, 交易哈希: {}", normalizedAddress, amount, transactionHash);
            return Map.of("success", true, "message", "质押成功", "transactionHash", transactionHash);
            
        } catch (Exception e) {
            logger.error("质押代币失败", e);
            return Map.of("success", false, "message", "质押失败: " + e.getMessage());
        }
    }
    
    /**
     * 解质押代币
     */
    @Transactional
    public Map<String, Object> unstakeTokens(String userAddress, BigInteger amount, String privateKey) {
        try {
            // 标准化用户地址为小写
            String normalizedAddress = userAddress.toLowerCase();
            
            // 获取用户余额记录
            TokenBalance balance = tokenBalanceService.getUserTokenBalance(normalizedAddress);
            
            // 将 BigInteger 转换为 BigDecimal
            BigDecimal amountDecimal = new BigDecimal(amount);
            
            if (balance.getStakedBalance().compareTo(amountDecimal) < 0) {
                logger.warn("用户 {} 质押余额不足，无法解质押", normalizedAddress);
                return Map.of("success", false, "message", "质押余额不足");
            }
            
            // 混合开发模式：解质押操作由前端MetaMask处理
            // 这里只记录本地解质押状态，实际智能合约调用由前端完成
            String transactionHash = "PENDING_FRONTEND_CALL"; // 占位符，实际由前端提供
            logger.info("混合开发模式：解质押操作由前端MetaMask处理");
            
            // 更新余额
            boolean updateResult = tokenBalanceService.unstakeTokens(normalizedAddress, amountDecimal);
            if (!updateResult) {
                logger.error("更新本地余额失败");
                return Map.of("success", false, "message", "更新余额失败");
            }
            
            // 保存解质押交易记录
            StakeTransaction stakeTransaction = new StakeTransaction();
            stakeTransaction.setUserAddress(normalizedAddress);
            stakeTransaction.setTransactionType("UNSTAKE");
            stakeTransaction.setAmount(new java.math.BigDecimal(amount.toString()));
            stakeTransaction.setTransactionHash(transactionHash);
            stakeTransaction.setStatus("CONFIRMED");
            stakeTransaction.setCreatedAt(LocalDateTime.now());
            stakeTransaction.setUpdatedAt(LocalDateTime.now());

            stakeTransactionService.saveStakeTransaction(stakeTransaction);
            
            logger.info("用户 {} 解质押代币成功: {} 积分, 交易哈希: {}", normalizedAddress, amount, transactionHash);
            return Map.of("success", true, "message", "解质押成功", "transactionHash", transactionHash);
            
        } catch (Exception e) {
            logger.error("解质押代币失败", e);
            return Map.of("success", false, "message", "解质押失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新交易哈希
     */
    public boolean updateTransactionHash(Long id, String transactionHash) {
        try {
            SleepData sleepData = sleepDataService.getById(id);
            if (sleepData == null) {
                logger.warn("睡眠数据记录不存在: {}", id);
                return false;
            }
            
            sleepData.setTransactionHash(transactionHash);
            boolean success = sleepDataService.updateById(sleepData);
            
            if (success) {
                logger.info("交易哈希更新成功: {} -> {}", id, transactionHash);
            } else {
                logger.error("交易哈希更新失败: {}", id);
            }
            
            return success;
            
        } catch (Exception e) {
            logger.error("更新交易哈希失败", e);
            return false;
        }
    }
    
    /**
     * 记录销毁代币交易
     */
    public Map<String, Object> recordBurnTransaction(String userAddress, String transactionHash, Double burnedAmount, String reason) {
        try {
            String normalizedAddress = userAddress.toLowerCase();
            
            // 创建销毁记录
            BurnTransaction burnTransaction = new BurnTransaction();
            burnTransaction.setUserAddress(normalizedAddress);
            burnTransaction.setTransactionHash(transactionHash);
            burnTransaction.setBurnedAmount(burnedAmount);
            burnTransaction.setReason(reason != null ? reason : "用户主动销毁");
            burnTransaction.setCreatedAt(LocalDateTime.now());
            burnTransaction.setUpdatedAt(LocalDateTime.now());
            
            // 保存销毁记录
            burnTransactionService.saveBurnTransaction(burnTransaction);
            
            logger.info("用户 {} 销毁代币记录成功: {} SLEEP, 交易哈希: {}, 原因: {}", 
                normalizedAddress, burnedAmount, transactionHash, reason);
            
            return Map.of(
                "success", true, 
                "message", "销毁记录保存成功", 
                "transactionHash", transactionHash,
                "burnedAmount", burnedAmount
            );
            
        } catch (Exception e) {
            logger.error("记录销毁代币交易失败", e);
            return Map.of("success", false, "message", "记录销毁交易失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户质押交易历史
     */
    public List<StakeTransaction> getUserStakeHistory(String userAddress) {
        try {
            String normalizedAddress = userAddress.toLowerCase();
            List<StakeTransaction> transactions = stakeTransactionService.getUserStakeHistory(normalizedAddress);
            logger.info("获取用户质押历史: 用户={}, 记录数={}", normalizedAddress, transactions.size());
            return transactions;
        } catch (Exception e) {
            logger.error("获取用户质押历史失败", e);
            return List.of();
        }
    }
}

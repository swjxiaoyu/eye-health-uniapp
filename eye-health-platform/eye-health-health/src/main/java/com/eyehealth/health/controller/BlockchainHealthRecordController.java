package com.eyehealth.health.controller;

import com.eyehealth.common.context.UserContext;
import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.health.service.BlockchainHealthRecordService;
import com.eyehealth.health.service.BlockchainDataAuthorizationService;
import com.eyehealth.health.vo.BlockchainHealthRecordVO;
import com.eyehealth.health.vo.BlockchainDataAuthorizationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 区块链健康记录控制器
 */
@RestController
@RequestMapping("/health/blockchain")
public class BlockchainHealthRecordController {
    
    @Autowired
    private BlockchainHealthRecordService blockchainHealthRecordService;
    
    @Autowired
    private BlockchainDataAuthorizationService authorizationService;
    
    /**
     * 添加区块链健康记录到数据库
     */
    @PostMapping("/record")
    public ResultVO<BlockchainHealthRecordVO> addBlockchainRecord(@RequestBody BlockchainHealthRecordVO recordVO) {
        // 从ThreadLocal中获取用户ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        // 添加记录
        BlockchainHealthRecordVO result = blockchainHealthRecordService.addRecord(userId, recordVO);
        return ResultVO.success("区块链记录保存成功", result);
    }
    
    /**
     * 获取用户的区块链健康记录列表
     */
    @GetMapping("/records")
    public ResultVO<List<BlockchainHealthRecordVO>> getBlockchainRecords() {
        // 从ThreadLocal中获取用户ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        List<BlockchainHealthRecordVO> records = blockchainHealthRecordService.getRecordsByUserId(userId);
        return ResultVO.success(records);
    }
    
    /**
     * 根据ID获取记录详情
     */
    @GetMapping("/record/{recordId}")
    public ResultVO<BlockchainHealthRecordVO> getRecordById(@PathVariable Long recordId) {
        BlockchainHealthRecordVO record = blockchainHealthRecordService.getRecordById(recordId);
        if (record == null) {
            return ResultVO.error("记录不存在");
        }
        return ResultVO.success(record);
    }
    
    /**
     * 根据交易哈希获取记录
     */
    @GetMapping("/record/transaction/{transactionHash}")
    public ResultVO<BlockchainHealthRecordVO> getRecordByTransactionHash(@PathVariable String transactionHash) {
        BlockchainHealthRecordVO record = blockchainHealthRecordService.getRecordByTransactionHash(transactionHash);
        if (record == null) {
            return ResultVO.error("记录不存在");
        }
        return ResultVO.success(record);
    }
    
    /**
     * 删除记录（软删除）
     */
    @DeleteMapping("/record/{recordId}")
    public ResultVO<Void> deleteRecord(@PathVariable Long recordId) {
        boolean success = blockchainHealthRecordService.deleteRecord(recordId);
        if (success) {
            return ResultVO.success("删除成功");
        } else {
            return ResultVO.error("删除失败");
        }
    }
    
    // ========== 授权相关接口 ==========
    
    /**
     * 添加区块链数据授权到数据库
     */
    @PostMapping("/authorization")
    public ResultVO<BlockchainDataAuthorizationVO> addAuthorization(@RequestBody BlockchainDataAuthorizationVO authorizationVO) {
        // 从ThreadLocal中获取用户ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        // 添加授权记录
        BlockchainDataAuthorizationVO result = authorizationService.addAuthorization(userId, authorizationVO);
        return ResultVO.success("授权记录保存成功", result);
    }
    
    /**
     * 获取用户的授权列表
     */
    @GetMapping("/authorizations")
    public ResultVO<List<BlockchainDataAuthorizationVO>> getAuthorizations() {
        // 从ThreadLocal中获取用户ID
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        List<BlockchainDataAuthorizationVO> authorizations = authorizationService.getAuthorizationsByOwnerId(userId);
        return ResultVO.success(authorizations);
    }
    
    /**
     * 撤销授权
     */
    @PostMapping("/authorization/revoke")
    public ResultVO<Void> revokeAuthorization(@RequestBody Map<String, String> params) {
        String authorizedAddress = params.get("authorizedAddress");
        String transactionHash = params.get("transactionHash");
        
        if (authorizedAddress == null || transactionHash == null) {
            return ResultVO.error("参数不完整");
        }
        
        boolean success = authorizationService.revokeAuthorization(authorizedAddress, transactionHash);
        if (success) {
            return ResultVO.success("授权已撤销");
        } else {
            return ResultVO.error("撤销失败，未找到有效的授权记录");
        }
    }
    
    /**
     * 根据被授权地址查询授权记录
     */
    @GetMapping("/authorizations/by-address/{authorizedAddress}")
    public ResultVO<List<BlockchainDataAuthorizationVO>> getAuthorizationsByAddress(@PathVariable String authorizedAddress) {
        List<BlockchainDataAuthorizationVO> authorizations = authorizationService.getAuthorizationsByAuthorizedAddress(authorizedAddress);
        return ResultVO.success(authorizations);
    }
}


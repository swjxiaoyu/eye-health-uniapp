package com.eyehealth.health.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.eyehealth.common.context.UserContext;
import com.eyehealth.health.entity.BlockchainDataAuthorization;
import com.eyehealth.health.mapper.BlockchainDataAuthorizationMapper;
import com.eyehealth.health.service.BlockchainDataAuthorizationService;
import com.eyehealth.health.vo.BlockchainDataAuthorizationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 区块链数据授权服务实现类
 */
@Service
public class BlockchainDataAuthorizationServiceImpl implements BlockchainDataAuthorizationService {
    
    @Autowired
    private BlockchainDataAuthorizationMapper authorizationMapper;
    
    @Override
    public BlockchainDataAuthorizationVO addAuthorization(Long userId, BlockchainDataAuthorizationVO authorizationVO) {
        BlockchainDataAuthorization authorization = new BlockchainDataAuthorization();
        BeanUtil.copyProperties(authorizationVO, authorization);
        authorization.setOwnerId(userId);
        
        // 如果 expireTime 是字符串，需要转换
        if (authorizationVO.getExpireTime() != null) {
            authorization.setExpireTime(authorizationVO.getExpireTime());
        } else if (authorizationVO.getDuration() != null) {
            // 如果没有设置过期时间，根据授权时长计算
            authorization.setExpireTime(LocalDateTime.now().plusSeconds(authorizationVO.getDuration()));
        }
        
        authorization.setCreatedTime(LocalDateTime.now());
        authorization.setUpdatedTime(LocalDateTime.now());
        authorizationMapper.insert(authorization);
        return convertToVO(authorization);
    }
    
    @Override
    public List<BlockchainDataAuthorizationVO> getAuthorizationsByOwnerId(Long ownerId) {
        List<BlockchainDataAuthorization> authorizations = authorizationMapper.selectByOwnerId(ownerId);
        return authorizations.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    @Override
    public boolean revokeAuthorization(String authorizedAddress, String transactionHash) {
        // 查询授权记录（根据被授权地址和当前用户ID）
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return false;
        }
        
        // 查询该用户的所有授权记录，找到匹配的地址且状态为有效的
        List<BlockchainDataAuthorization> authorizations = authorizationMapper.selectByOwnerId(userId);
        BlockchainDataAuthorization authorization = authorizations.stream()
            .filter(auth -> auth.getAuthorizedAddress().equalsIgnoreCase(authorizedAddress) 
                         && auth.getStatus() == 1) // 只撤销有效的授权
            .findFirst()
            .orElse(null);
        
        if (authorization != null) {
            // 更新状态为已撤销，并软删除记录
            authorization.setStatus(0);
            authorization.setDeleted(1); // 软删除
            authorization.setTransactionHash(transactionHash);
            authorization.setUpdatedTime(LocalDateTime.now());
            authorizationMapper.updateById(authorization);
            return true;
        }
        return false;
    }
    
    @Override
    public BlockchainDataAuthorizationVO getAuthorizationById(Long id) {
        BlockchainDataAuthorization authorization = authorizationMapper.selectById(id);
        return authorization != null ? convertToVO(authorization) : null;
    }
    
    @Override
    public List<BlockchainDataAuthorizationVO> getAuthorizationsByAuthorizedAddress(String authorizedAddress) {
        List<BlockchainDataAuthorization> authorizations = authorizationMapper.selectByAuthorizedAddress(authorizedAddress);
        return authorizations.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    /**
     * 实体转VO
     */
    private BlockchainDataAuthorizationVO convertToVO(BlockchainDataAuthorization authorization) {
        BlockchainDataAuthorizationVO vo = new BlockchainDataAuthorizationVO();
        BeanUtil.copyProperties(authorization, vo);
        return vo;
    }
}


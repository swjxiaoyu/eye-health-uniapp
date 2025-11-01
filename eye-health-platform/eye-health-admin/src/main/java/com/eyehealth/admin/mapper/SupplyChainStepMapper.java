package com.eyehealth.admin.mapper;

import com.eyehealth.admin.entity.SupplyChainStep;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 供应链环节Mapper接口
 */
@Mapper
public interface SupplyChainStepMapper {
    
    /**
     * 根据ID查询供应链环节
     */
    SupplyChainStep selectById(@Param("id") Long id);
    
    /**
     * 根据产品ID查询所有供应链环节
     */
    List<SupplyChainStep> selectByProductId(@Param("productId") String productId);
    
    /**
     * 根据商品ID查询所有供应链环节
     */
    List<SupplyChainStep> selectByGoodsId(@Param("goodsId") Long goodsId);
    
    /**
     * 新增供应链环节
     */
    int insert(SupplyChainStep step);
    
    /**
     * 更新供应链环节
     */
    int updateById(SupplyChainStep step);
    
    /**
     * 逻辑删除供应链环节
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 统计某个产品的环节数量
     */
    int countByProductId(@Param("productId") String productId);
}


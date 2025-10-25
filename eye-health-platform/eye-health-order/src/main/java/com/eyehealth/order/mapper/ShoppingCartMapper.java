package com.eyehealth.order.mapper;

import com.eyehealth.order.entity.ShoppingCart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 购物车Mapper接口
 */
@Mapper
public interface ShoppingCartMapper {
    
    /**
     * 根据用户ID查询购物车列表
     */
    List<ShoppingCart> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户ID和商品ID查询购物车项
     */
    ShoppingCart selectByUserIdAndGoodsId(@Param("userId") Long userId, @Param("goodsId") Long goodsId);
    
    /**
     * 根据用户ID和商品ID查询购物车项（包括已删除的记录）
     */
    ShoppingCart selectByUserIdAndGoodsIdIncludeDeleted(@Param("userId") Long userId, @Param("goodsId") Long goodsId);
    
    /**
     * 插入购物车项
     */
    int insert(ShoppingCart shoppingCart);
    
    /**
     * 更新购物车项
     */
    int updateById(ShoppingCart shoppingCart);
    
    /**
     * 批量更新购物车项
     */
    int updateBatchByIds(@Param("list") List<ShoppingCart> shoppingCarts);
    
    /**
     * 根据ID删除购物车项
     */
    int deleteById(@Param("id") Long id);
}


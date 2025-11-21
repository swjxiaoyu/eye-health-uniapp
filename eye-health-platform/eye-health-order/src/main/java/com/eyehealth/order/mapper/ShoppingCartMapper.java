package com.eyehealth.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eyehealth.order.entity.ShoppingCart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 购物车Mapper
 */
@Mapper
public interface ShoppingCartMapper extends BaseMapper<ShoppingCart> {
    
    /**
     * 根据用户ID查询购物车列表（包含商品信息）
     */
    List<ShoppingCart> selectCartListWithGoods(@Param("userId") Long userId);
    
    /**
     * 根据用户ID和商品ID查询购物车
     */
    ShoppingCart selectByUserIdAndGoodsId(@Param("userId") Long userId, @Param("goodsId") Long goodsId);
}









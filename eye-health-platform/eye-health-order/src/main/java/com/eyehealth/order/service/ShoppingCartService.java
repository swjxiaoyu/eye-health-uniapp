package com.eyehealth.order.service;

import com.eyehealth.order.vo.ShoppingCartVO;

import java.util.List;

/**
 * 购物车服务接口
 */
public interface ShoppingCartService {
    
    /**
     * 添加到购物车
     */
    ShoppingCartVO addToCart(Long userId, Long goodsId, Integer quantity);
    
    /**
     * 获取购物车列表
     */
    List<ShoppingCartVO> getCartList(Long userId);
    
    /**
     * 更新购物车商品数量
     */
    ShoppingCartVO updateCartItem(Long userId, Long goodsId, Integer quantity);
    
    /**
     * 删除购物车商品
     */
    void deleteCartItem(Long userId, Long goodsId);
    
    /**
     * 清空购物车
     */
    void clearCart(Long userId);
}









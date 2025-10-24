package com.eyehealth.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eyehealth.order.entity.ShoppingCart;

import java.util.List;

/**
 * 购物车服务接口
 */
public interface ShoppingCartService extends IService<ShoppingCart> {
    
    /**
     * 添加到购物车
     */
    void addToCart(Long userId, Long goodsId, Integer quantity);
    
    /**
     * 更新购物车商品数量
     */
    void updateCartQuantity(Long userId, Long goodsId, Integer quantity);
    
    /**
     * 删除购物车商品
     */
    void removeFromCart(Long userId, Long goodsId);
    
    /**
     * 获取用户购物车列表
     */
    List<ShoppingCart> getUserCart(Long userId);
    
    /**
     * 清空购物车
     */
    void clearCart(Long userId);
}


package com.eyehealth.order.service.impl;

import com.eyehealth.order.entity.ShoppingCart;
import com.eyehealth.order.mapper.ShoppingCartMapper;
import com.eyehealth.order.service.ShoppingCartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 购物车服务实现类
 */
@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {
    
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    
    @Override
    public void addToCart(Long userId, Long goodsId, Integer quantity) {
        // 检查商品是否已存在
        ShoppingCart existingCart = shoppingCartMapper.selectByUserIdAndGoodsId(userId, goodsId);
        
        if (existingCart != null) {
            // 更新数量
            existingCart.setQuantity(existingCart.getQuantity() + quantity);
            existingCart.setUpdatedTime(LocalDateTime.now());
            shoppingCartMapper.updateById(existingCart);
        } else {
            // 新增购物车项
            ShoppingCart cart = new ShoppingCart();
            cart.setUserId(userId);
            cart.setGoodsId(goodsId);
            cart.setQuantity(quantity);
            cart.setCreatedTime(LocalDateTime.now());
            cart.setUpdatedTime(LocalDateTime.now());
            cart.setDeleted(0);
            shoppingCartMapper.insert(cart);
        }
    }
    
    @Override
    public void updateCartQuantity(Long userId, Long goodsId, Integer quantity) {
        ShoppingCart cart = shoppingCartMapper.selectByUserIdAndGoodsId(userId, goodsId);
        if (cart != null) {
            cart.setQuantity(quantity);
            cart.setUpdatedTime(LocalDateTime.now());
            shoppingCartMapper.updateById(cart);
        }
    }
    
    @Override
    public void removeFromCart(Long userId, Long goodsId) {
        ShoppingCart cart = shoppingCartMapper.selectByUserIdAndGoodsId(userId, goodsId);
        if (cart != null) {
            cart.setDeleted(1);
            cart.setUpdatedTime(LocalDateTime.now());
            shoppingCartMapper.updateById(cart);
        }
    }
    
    @Override
    public List<ShoppingCart> getUserCart(Long userId) {
        return shoppingCartMapper.selectByUserId(userId);
    }
    
    @Override
    public void clearCart(Long userId) {
        List<ShoppingCart> carts = shoppingCartMapper.selectByUserId(userId);
        for (ShoppingCart cart : carts) {
            cart.setDeleted(1);
            cart.setUpdatedTime(LocalDateTime.now());
        }
        if (!carts.isEmpty()) {
            shoppingCartMapper.updateBatchByIds(carts);
        }
    }
}


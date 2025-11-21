package com.eyehealth.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.eyehealth.order.entity.ShoppingCart;
import com.eyehealth.order.mapper.ShoppingCartMapper;
import com.eyehealth.order.service.ShoppingCartService;
import com.eyehealth.order.vo.ShoppingCartVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 购物车服务实现类
 */
@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {
    
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShoppingCartVO addToCart(Long userId, Long goodsId, Integer quantity) {
        // 查询是否已存在
        ShoppingCart existing = shoppingCartMapper.selectByUserIdAndGoodsId(userId, goodsId);
        
        if (existing != null) {
            // 更新数量
            existing.setQuantity(existing.getQuantity() + quantity);
            existing.setUpdatedTime(LocalDateTime.now());
            shoppingCartMapper.updateById(existing);
        } else {
            // 新增
            ShoppingCart cart = new ShoppingCart();
            cart.setUserId(userId);
            cart.setGoodsId(goodsId);
            cart.setQuantity(quantity);
            cart.setCreatedTime(LocalDateTime.now());
            cart.setUpdatedTime(LocalDateTime.now());
            cart.setDeleted(0);
            shoppingCartMapper.insert(cart);
            existing = cart;
        }
        
        // 转换为VO（需要查询商品信息）
        return convertToVO(existing);
    }
    
    @Override
    public List<ShoppingCartVO> getCartList(Long userId) {
        List<ShoppingCart> cartList = shoppingCartMapper.selectCartListWithGoods(userId);
        return cartList.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShoppingCartVO updateCartItem(Long userId, Long goodsId, Integer quantity) {
        ShoppingCart cart = shoppingCartMapper.selectByUserIdAndGoodsId(userId, goodsId);
        if (cart == null) {
            throw new RuntimeException("购物车商品不存在");
        }
        
        cart.setQuantity(quantity);
        cart.setUpdatedTime(LocalDateTime.now());
        shoppingCartMapper.updateById(cart);
        
        return convertToVO(cart);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCartItem(Long userId, Long goodsId) {
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, userId)
               .eq(ShoppingCart::getGoodsId, goodsId);
        shoppingCartMapper.delete(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearCart(Long userId) {
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, userId);
        shoppingCartMapper.delete(wrapper);
    }
    
    /**
     * 转换为VO
     */
    private ShoppingCartVO convertToVO(ShoppingCart cart) {
        ShoppingCartVO vo = new ShoppingCartVO();
        vo.setId(cart.getId());
        vo.setUserId(cart.getUserId());
        vo.setGoodsId(cart.getGoodsId());
        vo.setQuantity(cart.getQuantity());
        
        // 从关联查询结果中获取商品信息
        if (cart.getGoodsName() != null) {
            vo.setGoodsName(cart.getGoodsName());
        }
        if (cart.getGoodsPrice() != null) {
            vo.setGoodsPrice(cart.getGoodsPrice());
        }
        if (cart.getGoodsImage() != null) {
            vo.setGoodsImage(cart.getGoodsImage());
        }
        
        return vo;
    }
}


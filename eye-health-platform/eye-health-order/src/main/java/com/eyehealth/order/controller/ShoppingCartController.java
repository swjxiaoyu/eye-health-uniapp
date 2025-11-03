package com.eyehealth.order.controller;

import com.eyehealth.common.context.UserContext;
import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.order.entity.ShoppingCart;
import com.eyehealth.order.service.ShoppingCartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 购物车控制器
 */
@RestController
@RequestMapping("/cart")
class ShoppingCartController {
    
    @Autowired
    private ShoppingCartService shoppingCartService;
    
    /**
     * 添加到购物车
     */
    @PostMapping("/add")
    public ResultVO<Void> addToCart(@RequestParam Long goodsId,
                                    @RequestParam Integer quantity) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        shoppingCartService.addToCart(userId, goodsId, quantity);
        return ResultVO.success("添加到购物车成功");
    }
    
    /**
     * 更新购物车商品数量
     */
    @PutMapping("/update")
    public ResultVO<Void> updateCartQuantity(@RequestParam Long goodsId,
                                             @RequestParam Integer quantity) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        shoppingCartService.updateCartQuantity(userId, goodsId, quantity);
        return ResultVO.success("更新成功");
    }
    
    /**
     * 删除购物车商品
     */
    @DeleteMapping("/remove/{goodsId}")
    public ResultVO<Void> removeFromCart(@PathVariable Long goodsId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        shoppingCartService.removeFromCart(userId, goodsId);
        return ResultVO.success("删除成功");
    }
    
    /**
     * 获取用户购物车列表
     */
    @GetMapping("/list")
    public ResultVO<List<ShoppingCart>> getUserCart() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        List<ShoppingCart> cartList = shoppingCartService.getUserCart(userId);
        return ResultVO.success(cartList);
    }
    
    /**
     * 清空购物车
     */
    @DeleteMapping("/clear")
    public ResultVO<Void> clearCart() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        shoppingCartService.clearCart(userId);
        return ResultVO.success("购物车已清空");
    }}
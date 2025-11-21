package com.eyehealth.order.controller;

import com.eyehealth.common.context.UserContext;
import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.order.service.ShoppingCartService;
import com.eyehealth.order.vo.ShoppingCartVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 购物车控制器
 */
@RestController
@RequestMapping("/cart")
public class ShoppingCartController {
    
    @Autowired
    private ShoppingCartService shoppingCartService;
    
    /**
     * 添加到购物车
     */
    @PostMapping("/add")
    public ResultVO<ShoppingCartVO> addToCart(
            @RequestParam Long goodsId,
            @RequestParam Integer quantity) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        try {
            ShoppingCartVO cartVO = shoppingCartService.addToCart(userId, goodsId, quantity);
            return ResultVO.success("添加成功", cartVO);
        } catch (Exception e) {
            return ResultVO.error("添加失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取购物车列表
     */
    @GetMapping("/list")
    public ResultVO<List<ShoppingCartVO>> getCartList() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        try {
            List<ShoppingCartVO> cartList = shoppingCartService.getCartList(userId);
            return ResultVO.success(cartList);
        } catch (Exception e) {
            return ResultVO.error("获取购物车列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新购物车商品数量
     */
    @PutMapping("/update")
    public ResultVO<ShoppingCartVO> updateCartItem(
            @RequestParam Long goodsId,
            @RequestParam Integer quantity) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        try {
            ShoppingCartVO cartVO = shoppingCartService.updateCartItem(userId, goodsId, quantity);
            return ResultVO.success("更新成功", cartVO);
        } catch (Exception e) {
            return ResultVO.error("更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除购物车商品
     */
    @DeleteMapping("/remove/{goodsId}")
    public ResultVO<Void> deleteCartItem(@PathVariable Long goodsId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        try {
            shoppingCartService.deleteCartItem(userId, goodsId);
            return ResultVO.success("删除成功");
        } catch (Exception e) {
            return ResultVO.error("删除失败：" + e.getMessage());
        }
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
        
        try {
            shoppingCartService.clearCart(userId);
            return ResultVO.success("清空成功");
        } catch (Exception e) {
            return ResultVO.error("清空失败：" + e.getMessage());
        }
    }
}









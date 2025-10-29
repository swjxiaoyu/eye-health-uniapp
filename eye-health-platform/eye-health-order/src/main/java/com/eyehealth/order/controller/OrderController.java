package com.eyehealth.order.controller;

import com.eyehealth.common.context.UserContext;
import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.order.dto.OrderCreateRequest;
import com.eyehealth.order.entity.ShoppingCart;
import com.eyehealth.order.service.OrderService;
import com.eyehealth.order.service.ShoppingCartService;
import com.eyehealth.order.vo.OrderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/order")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    /**
     * 创建订单
     */
    @PostMapping("/create")
    public ResultVO<OrderVO> createOrder(@RequestBody OrderCreateRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        OrderVO orderVO = orderService.createOrder(userId, request);
        return ResultVO.success("订单创建成功", orderVO);
    }
    
    /**
     * 获取用户订单列表
     */
    @GetMapping("/list")
    public ResultVO<List<OrderVO>> getUserOrders(@RequestParam(required = false) Integer status,
                                                @RequestParam(defaultValue = "1") Integer current,
                                                @RequestParam(defaultValue = "10") Integer size) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        List<OrderVO> orders = orderService.getUserOrders(userId, status, current, size);
        return ResultVO.success(orders);
    }
    
    /**
     * 获取订单详情
     */
    @GetMapping("/{orderId}")
    public ResultVO<OrderVO> getOrderDetail(@PathVariable Long orderId) {
        OrderVO orderVO = orderService.getOrderDetail(orderId);
        return ResultVO.success(orderVO);
    }
    
    /**
     * 取消订单
     */
    @PutMapping("/{orderId}/cancel")
    public ResultVO<Void> cancelOrder(@PathVariable Long orderId,
                                     @RequestParam String reason) {
        orderService.cancelOrder(orderId, reason);
        return ResultVO.success("订单已取消");
    }
    
    /**
     * 确认收货
     */
    @PutMapping("/{orderId}/confirm")
    public ResultVO<Void> confirmOrder(@PathVariable Long orderId) {
        orderService.confirmOrder(orderId);
        return ResultVO.success("确认收货成功");
    }
    
    /**
     * 更新订单支付状态
     */
    @PutMapping("/{orderId}/payment-status")
    public ResultVO<Void> updateOrderPaymentStatus(@PathVariable Long orderId,
                                                   @RequestBody java.util.Map<String, Object> paymentData) {
        orderService.updateOrderPaymentStatus(orderId, paymentData);
        return ResultVO.success("订单支付状态更新成功");
    }
}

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
    }
}


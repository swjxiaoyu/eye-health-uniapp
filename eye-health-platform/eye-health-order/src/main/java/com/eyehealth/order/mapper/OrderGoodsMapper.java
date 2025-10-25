package com.eyehealth.order.mapper;

import com.eyehealth.order.entity.OrderGoods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单商品Mapper接口
 */
@Mapper
public interface OrderGoodsMapper {
    
    /**
     * 插入订单商品
     */
    int insert(OrderGoods orderGoods);
    
    /**
     * 批量插入订单商品
     */
    int insertBatch(@Param("orderGoodsList") List<OrderGoods> orderGoodsList);
    
    /**
     * 根据订单ID查询订单商品列表
     */
    List<OrderGoods> selectByOrderId(@Param("orderId") Long orderId);
    
    /**
     * 根据订单ID删除订单商品
     */
    int deleteByOrderId(@Param("orderId") Long orderId);
}

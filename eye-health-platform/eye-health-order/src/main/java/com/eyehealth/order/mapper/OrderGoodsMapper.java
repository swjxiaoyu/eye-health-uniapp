package com.eyehealth.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eyehealth.order.entity.OrderGoods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单商品Mapper
 */
@Mapper
public interface OrderGoodsMapper extends BaseMapper<OrderGoods> {
    
    /**
     * 根据订单ID查询订单商品列表
     */
    List<OrderGoods> selectByOrderId(@Param("orderId") Long orderId);
}









package com.eyehealth.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eyehealth.order.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单Mapper
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
    
    /**
     * 根据用户ID查询订单列表
     */
    List<Order> selectOrderListByUserId(@Param("userId") Long userId, 
                                        @Param("status") Integer status,
                                        @Param("offset") Integer offset,
                                        @Param("size") Integer size);
    
    /**
     * 根据用户ID统计订单总数
     */
    Long countOrderByUserId(@Param("userId") Long userId, @Param("status") Integer status);
}









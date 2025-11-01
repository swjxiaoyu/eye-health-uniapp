package com.eyehealth.order.mapper;

import com.eyehealth.order.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单Mapper接口
 */
@Mapper
public interface OrderMapper {
    
    /**
     * 插入订单
     */
    int insert(Order order);
    
    /**
     * 根据ID查询订单
     */
    Order selectById(@Param("id") Long id);
    
    /**
     * 根据ID更新订单
     */
    int updateById(Order order);
    
    /**
     * 根据用户ID查询订单列表
     */
    List<Order> selectByUserId(@Param("userId") Long userId, 
                              @Param("status") Integer status,
                              @Param("offset") int offset, 
                              @Param("size") int size);
    
    /**
     * 根据订单号查询订单
     */
    Order selectByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 管理端：按状态分页查询所有订单
     */
    List<Order> selectAll(@Param("status") Integer status,
                          @Param("keyword") String keyword,
                          @Param("offset") int offset,
                          @Param("size") int size);

    /**
     * 管理端：统计订单总数（可按状态）
     */
    int countAll(@Param("status") Integer status,
                 @Param("keyword") String keyword);

    /**
     * 管理端：总销售额（状态 2/3/4）
     */
    java.math.BigDecimal sumRevenue();

    /**
     * 管理端：最新订单（按创建时间倒序）
     */
    java.util.List<Order> selectLatest(@Param("limit") int limit);

    /**
     * 近N天 订单数量与营收趋势（按天）
     */
    java.util.List<java.util.Map<String, Object>> selectDailyOrderStats(@Param("days") int days);

    /**
     * 订单状态分布
     */
    java.util.List<java.util.Map<String, Object>> selectStatusDistribution();

    /**
     * 管理端：订单发货（更新状态为已发货，设置发货时间）
     */
    int shipOrder(@Param("id") Long id);
    
    /**
     * 今日订单数
     */
    int countTodayOrders();
    
    /**
     * 今日营收
     */
    java.math.BigDecimal sumTodayRevenue();
}


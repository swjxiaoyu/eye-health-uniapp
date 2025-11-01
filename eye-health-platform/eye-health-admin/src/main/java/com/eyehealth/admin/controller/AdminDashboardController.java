package com.eyehealth.admin.controller;

import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.coupon.mapper.CouponMapper;
import com.eyehealth.goods.entity.Goods;
import com.eyehealth.goods.mapper.GoodsMapper;
import com.eyehealth.goods.mapper.GoodsReviewMapper;
import com.eyehealth.health.mapper.BlockchainHealthRecordMapper;
import com.eyehealth.order.entity.Order;
import com.eyehealth.order.mapper.OrderMapper;
import com.eyehealth.user.mapper.UserMapper;
import com.eyehealth.ai.mapper.ChatSessionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/dashboard")
public class AdminDashboardController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private CouponMapper couponMapper;
    
    @Autowired
    private GoodsReviewMapper goodsReviewMapper;
    
    @Autowired
    private BlockchainHealthRecordMapper healthRecordMapper;
    
    @Autowired
    private ChatSessionMapper chatSessionMapper;

    @GetMapping("/overview")
    public ResultVO<Map<String, Object>> overview() {
        int users = userMapper.countAll();
        int goods = goodsMapper.countAll();
        int orders = orderMapper.countAll(null, null);
        BigDecimal revenue = orderMapper.sumRevenue();
        List<Order> latestOrders = orderMapper.selectLatest(5);

        // 今日数据
        int todayOrders = orderMapper.countTodayOrders();
        BigDecimal todayRevenue = orderMapper.sumTodayRevenue();
        int todayUsers = userMapper.countTodayUsers();
        
        // 待处理订单
        int pendingOrders = orderMapper.countAll(1, null); // 待支付
        int paidOrders = orderMapper.countAll(2, null);  // 已支付待发货
        
        // 库存预警（库存<10的商品数）
        int lowStockGoods = goodsMapper.countLowStock(10);

        Map<String, Object> data = new HashMap<>();
        data.put("users", users);
        data.put("goods", goods);
        data.put("orders", orders);
        data.put("revenue", revenue);
        data.put("latestOrders", latestOrders);
        
        // 今日数据
        data.put("todayOrders", todayOrders);
        data.put("todayRevenue", todayRevenue);
        data.put("todayUsers", todayUsers);
        
        // 待处理数据
        data.put("pendingOrders", pendingOrders);
        data.put("paidOrders", paidOrders);
        data.put("lowStockGoods", lowStockGoods);
        
        // 其他统计数据
        int coupons = couponMapper.count(null, null, null);
        int todayCoupons = couponMapper.countTodayIssued();
        int healthRecords = healthRecordMapper.count(null, null);
        int todayHealthRecords = healthRecordMapper.countTodayRecords();
        int reviews = goodsReviewMapper.count(null, null, null, null);
        Long chatSessionsLong = chatSessionMapper.selectCount(
            new LambdaQueryWrapper<com.eyehealth.ai.entity.ChatSession>()
                .eq(com.eyehealth.ai.entity.ChatSession::getDeleted, 0)
        );
        int chatSessions = chatSessionsLong != null ? chatSessionsLong.intValue() : 0;
        
        // 业务指标
        BigDecimal avgOrderAmount = BigDecimal.ZERO;
        if (orders > 0 && revenue.compareTo(BigDecimal.ZERO) > 0) {
            avgOrderAmount = revenue.divide(BigDecimal.valueOf(orders), 2, RoundingMode.HALF_UP);
        }
        
        // 热门商品TOP10（按销量）
        List<Goods> topGoods = goodsMapper.selectTopSalesGoods(10);
        
        data.put("coupons", coupons);
        data.put("todayCoupons", todayCoupons);
        data.put("healthRecords", healthRecords);
        data.put("todayHealthRecords", todayHealthRecords);
        data.put("reviews", reviews);
        data.put("chatSessions", chatSessions);
        data.put("avgOrderAmount", avgOrderAmount);
        data.put("topGoods", topGoods);
        
        return ResultVO.success(data);
    }
    
    /**
     * 用户增长趋势（近30天）
     */
    @GetMapping("/user-growth")
    public ResultVO<Map<String, Object>> userGrowth() {
        List<Map<String, Object>> rows = userMapper.selectDailyUserStats(30);
        String[] x = new String[rows.size()];
        int[] users = new int[rows.size()];
        for (int i = 0; i < rows.size(); i++) {
            Map<String, Object> r = rows.get(i);
            x[i] = String.valueOf(r.get("day"));
            users[i] = ((Number) r.get("users")).intValue();
        }
        Map<String, Object> data = new HashMap<>();
        data.put("xAxis", x);
        data.put("users", users);
        return ResultVO.success(data);
    }
    
    /**
     * 商品分类销售统计
     */
    @GetMapping("/category-sales")
    public ResultVO<List<Map<String, Object>>> categorySales() {
        List<Map<String, Object>> data = goodsMapper.selectCategorySalesStats();
        return ResultVO.success(data);
    }

    @GetMapping("/order-stats")
    public ResultVO<Map<String, Object>> orderStats(Integer days) {
        int d = (days == null || days < 1 || days > 60) ? 7 : days;
        List<Map<String, Object>> rows = orderMapper.selectDailyOrderStats(d);
        String[] x = new String[rows.size()];
        int[] orders = new int[rows.size()];
        java.math.BigDecimal[] revenue = new java.math.BigDecimal[rows.size()];
        for (int i = 0; i < rows.size(); i++) {
            Map<String, Object> r = rows.get(i);
            x[i] = String.valueOf(r.get("day"));
            orders[i] = ((Number) r.get("orders")).intValue();
            Object rev = r.get("revenue");
            revenue[i] = rev == null ? java.math.BigDecimal.ZERO : new java.math.BigDecimal(String.valueOf(rev));
        }
        Map<String, Object> data = new HashMap<>();
        data.put("xAxis", x);
        data.put("orders", orders);
        data.put("revenue", revenue);
        return ResultVO.success(data);
    }

    @GetMapping("/status-distribution")
    public ResultVO<List<Map<String, Object>>> statusDistribution() {
        return ResultVO.success(orderMapper.selectStatusDistribution());
    }
}



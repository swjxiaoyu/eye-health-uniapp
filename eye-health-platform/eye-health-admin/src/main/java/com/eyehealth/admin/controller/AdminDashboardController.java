package com.eyehealth.admin.controller;

import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.goods.mapper.GoodsMapper;
import com.eyehealth.order.entity.Order;
import com.eyehealth.order.mapper.OrderMapper;
import com.eyehealth.user.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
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

    @GetMapping("/overview")
    public ResultVO<Map<String, Object>> overview() {
        int users = userMapper.countAll();
        int goods = goodsMapper.countAll();
        int orders = orderMapper.countAll(null, null);
        BigDecimal revenue = orderMapper.sumRevenue();
        List<Order> latestOrders = orderMapper.selectLatest(5);

        Map<String, Object> data = new HashMap<>();
        data.put("users", users);
        data.put("goods", goods);
        data.put("orders", orders);
        data.put("revenue", revenue);
        data.put("latestOrders", latestOrders);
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



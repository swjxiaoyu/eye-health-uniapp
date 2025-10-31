package com.eyehealth.admin.controller;

import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.order.entity.Order;
import com.eyehealth.order.mapper.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/orders")
public class AdminOrderController {

    @Autowired
    private OrderMapper orderMapper;

    @GetMapping
    public ResultVO<Map<String,Object>> list(@RequestParam(required = false) String status,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "10") Integer size){
        int current = Math.max(1, page);
        int pageSize = Math.max(1, size);
        int offset = (current - 1) * pageSize;
        Integer statusCode = null;
        if (status != null && !status.isEmpty()) {
            switch (status) {
                case "pending": statusCode = 1; break;
                case "paid": statusCode = 2; break;
                case "shipped": statusCode = 3; break;
                case "completed": statusCode = 4; break;
                case "cancelled": statusCode = 5; break;
                default:
                    try { statusCode = Integer.valueOf(status); } catch (Exception ignored) {}
            }
        }
        List<Order> records = orderMapper.selectAll(statusCode, keyword, offset, pageSize);
        int total = orderMapper.countAll(statusCode, keyword);
        Map<String,Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", total);
        return ResultVO.success(data);
    }

    @GetMapping("/{id}")
    public ResultVO<Order> detail(@PathVariable Long id){
        return ResultVO.success(orderMapper.selectById(id));
    }
}



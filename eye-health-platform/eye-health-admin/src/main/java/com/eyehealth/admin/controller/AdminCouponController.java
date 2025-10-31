package com.eyehealth.admin.controller;

import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.coupon.entity.Coupon;
import com.eyehealth.coupon.mapper.CouponMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/coupons")
public class AdminCouponController {

    @Autowired
    private CouponMapper couponMapper;

    @GetMapping
    public ResultVO<Map<String,Object>> list(@RequestParam(required = false) String type,
                                            @RequestParam(required = false) String status,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "10") Integer size){
        Integer typeInt = null;
        if (type != null && !type.isEmpty()) {
            typeInt = switch (type) { case "discount" -> 1; case "percent" -> 2; case "cash" -> 3; default -> null; };
        }
        Integer statusInt = null;
        if (status != null && !status.isEmpty()) {
            statusInt = switch (status) { case "active" -> 1; case "ended" -> 2; case "expired" -> 3; default -> null; };
        }

        int current = Math.max(1, page);
        int pageSize = Math.max(1, size);
        int offset = (current - 1) * pageSize;

        List<Coupon> records = couponMapper.selectPage(typeInt, statusInt, keyword, offset, pageSize);
        int total = couponMapper.count(typeInt, statusInt, keyword);

        Map<String,Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", total);
        return ResultVO.success(data);
    }

    @GetMapping("/{id}")
    public ResultVO<Coupon> detail(@PathVariable Long id) {
        return ResultVO.success(couponMapper.selectById(id));
    }

    @PostMapping
    public ResultVO<Coupon> create(@RequestBody Coupon coupon) {
        int rows = couponMapper.insert(coupon);
        Coupon saved = coupon.getId() != null ? couponMapper.selectById(coupon.getId()) : null;
        return ResultVO.success(rows > 0 ? "创建成功" : "创建失败", saved != null ? saved : coupon);
    }

    @PutMapping("/{id}")
    public ResultVO<Coupon> update(@PathVariable Long id, @RequestBody Coupon coupon) {
        coupon.setId(id);
        int rows = couponMapper.updateById(coupon);
        Coupon saved = couponMapper.selectById(id);
        return ResultVO.success(rows > 0 ? "更新成功" : "更新失败", saved != null ? saved : coupon);
    }

    @DeleteMapping("/{id}")
    public ResultVO<Void> delete(@PathVariable Long id) {
        couponMapper.deleteById(id);
        return ResultVO.success("删除成功");
    }
}



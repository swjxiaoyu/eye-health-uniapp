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
        try {
            // 必填字段校验
            if (coupon.getName() == null || coupon.getName().trim().isEmpty()) {
                return ResultVO.error("优惠券名称不能为空");
            }
        if (coupon.getType() == null) {
            return ResultVO.error("优惠券类型不能为空");
        }
        if (coupon.getStatus() == null) {
            return ResultVO.error("优惠券状态不能为空");
        }
        if (coupon.getTotalCount() == null || coupon.getTotalCount() < 0) {
            return ResultVO.error("总数量不能为空且必须大于等于0");
        }
        if (coupon.getValidStartTime() == null) {
            return ResultVO.error("有效期开始时间不能为空");
        }
        if (coupon.getValidEndTime() == null) {
            return ResultVO.error("有效期结束时间不能为空");
        }
        if (coupon.getValidStartTime().isAfter(coupon.getValidEndTime())) {
            return ResultVO.error("开始时间不能晚于结束时间");
        }
        // 根据类型校验金额或折扣率
        if (coupon.getType() == 1 || coupon.getType() == 3) {
            // 满减券或现金券需要优惠金额
            if (coupon.getDiscountAmount() == null || coupon.getDiscountAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                return ResultVO.error("优惠金额必须大于0");
            }
        } else if (coupon.getType() == 2) {
            // 折扣券需要折扣率
            if (coupon.getDiscountRate() == null || coupon.getDiscountRate().compareTo(java.math.BigDecimal.ZERO) <= 0 
                || coupon.getDiscountRate().compareTo(java.math.BigDecimal.ONE) >= 0) {
                return ResultVO.error("折扣率必须在0-1之间");
            }
        }
        
        if (coupon.getUsedCount() == null) {
            coupon.setUsedCount(0);
        }
        if (coupon.getCode() != null && coupon.getCode().trim().isEmpty()) {
            coupon.setCode(null);
        }
        
            int rows = couponMapper.insert(coupon);
            Coupon saved = coupon.getId() != null ? couponMapper.selectById(coupon.getId()) : null;
            return ResultVO.success(rows > 0 ? "创建成功" : "创建失败", saved != null ? saved : coupon);
        } catch (org.springframework.jdbc.BadSqlGrammarException e) {
            String errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.contains("Unknown column")) {
                return ResultVO.error("数据库字段错误，请检查表结构是否正确");
            }
            return ResultVO.error("数据库操作失败：" + (e.getCause() != null ? e.getCause().getMessage() : e.getMessage()));
        } catch (Exception e) {
            return ResultVO.error("创建失败：" + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        }
    }

    @PutMapping("/{id}")
    public ResultVO<Coupon> update(@PathVariable Long id, @RequestBody Coupon coupon) {
        try {
            // 必填字段校验
            if (coupon.getName() == null || coupon.getName().trim().isEmpty()) {
                return ResultVO.error("优惠券名称不能为空");
            }
        if (coupon.getType() == null) {
            return ResultVO.error("优惠券类型不能为空");
        }
        if (coupon.getStatus() == null) {
            return ResultVO.error("优惠券状态不能为空");
        }
        if (coupon.getTotalCount() == null || coupon.getTotalCount() < 0) {
            return ResultVO.error("总数量不能为空且必须大于等于0");
        }
        if (coupon.getValidStartTime() != null && coupon.getValidEndTime() != null 
            && coupon.getValidStartTime().isAfter(coupon.getValidEndTime())) {
            return ResultVO.error("开始时间不能晚于结束时间");
        }
        // 根据类型校验金额或折扣率
        if (coupon.getType() == 1 || coupon.getType() == 3) {
            if (coupon.getDiscountAmount() != null && coupon.getDiscountAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                return ResultVO.error("优惠金额必须大于0");
            }
        } else if (coupon.getType() == 2) {
            if (coupon.getDiscountRate() != null && (coupon.getDiscountRate().compareTo(java.math.BigDecimal.ZERO) <= 0 
                || coupon.getDiscountRate().compareTo(java.math.BigDecimal.ONE) >= 0)) {
                return ResultVO.error("折扣率必须在0-1之间");
            }
        }
        
        if (coupon.getCode() != null && coupon.getCode().trim().isEmpty()) {
            coupon.setCode(null);
        }
        
            coupon.setId(id);
            int rows = couponMapper.updateById(coupon);
            Coupon saved = couponMapper.selectById(id);
            return ResultVO.success(rows > 0 ? "更新成功" : "更新失败", saved != null ? saved : coupon);
        } catch (org.springframework.jdbc.BadSqlGrammarException e) {
            String errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.contains("Unknown column")) {
                return ResultVO.error("数据库字段错误，请检查表结构是否正确");
            }
            return ResultVO.error("数据库操作失败：" + (e.getCause() != null ? e.getCause().getMessage() : e.getMessage()));
        } catch (Exception e) {
            return ResultVO.error("更新失败：" + (e.getMessage() != null ? e.getMessage() : "未知错误"));
        }
    }

    @DeleteMapping("/{id}")
    public ResultVO<Void> delete(@PathVariable Long id) {
        couponMapper.deleteById(id);
        return ResultVO.success("删除成功");
    }
}



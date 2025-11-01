package com.eyehealth.admin.controller;

import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.goods.entity.GoodsReview;
import com.eyehealth.goods.mapper.GoodsReviewMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台管理 - 商品评价管理
 */
@RestController
@RequestMapping("/admin/goods/reviews")
public class AdminGoodsReviewController {

    @Autowired
    private GoodsReviewMapper goodsReviewMapper;

    /**
     * 分页查询评价列表
     */
    @GetMapping
    public ResultVO<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long goodsId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer rating,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size
    ) {
        int current = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        int offset = (current - 1) * pageSize;

        List<GoodsReview> records = goodsReviewMapper.selectList(keyword, goodsId, userId, rating, offset, pageSize);
        int total = goodsReviewMapper.count(keyword, goodsId, userId, rating);

        Map<String, Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", total);
        return ResultVO.success(data);
    }

    /**
     * 查看评价详情
     */
    @GetMapping("/{id}")
    public ResultVO<GoodsReview> detail(@PathVariable Long id) {
        GoodsReview review = goodsReviewMapper.selectById(id);
        if (review == null) {
            return ResultVO.error("评价不存在");
        }
        return ResultVO.success(review);
    }

    /**
     * 删除评价（软删除）
     */
    @DeleteMapping("/{id}")
    public ResultVO<Void> delete(@PathVariable Long id) {
        int rows = goodsReviewMapper.deleteById(id);
        return ResultVO.success(rows > 0 ? "删除成功" : "删除失败");
    }
}


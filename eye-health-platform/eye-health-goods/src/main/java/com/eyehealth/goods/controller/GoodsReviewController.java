package com.eyehealth.goods.controller;

import com.eyehealth.common.context.UserContext;
import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.goods.dto.GoodsReviewDTO;
import com.eyehealth.goods.service.GoodsReviewService;
import com.eyehealth.goods.vo.GoodsReviewVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品评价控制器
 */
@RestController
@RequestMapping("/goods/review")
public class GoodsReviewController {
    
    @Autowired
    private GoodsReviewService reviewService;
    
    /**
     * 提交商品评价
     */
    @PostMapping("/submit")
    public ResultVO<GoodsReviewVO> submitReview(@RequestBody GoodsReviewDTO reviewDTO) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        try {
            GoodsReviewVO review = reviewService.submitReview(userId, reviewDTO);
            return ResultVO.success("评价提交成功", review);
        } catch (Exception e) {
            return ResultVO.error(e.getMessage());
        }
    }
    
    /**
     * 获取订单的评价列表
     */
    @GetMapping("/order/{orderId}")
    public ResultVO<List<GoodsReviewVO>> getReviewsByOrder(@PathVariable Long orderId) {
        List<GoodsReviewVO> reviews = reviewService.getReviewsByOrderId(orderId);
        return ResultVO.success(reviews);
    }
    
    /**
     * 获取商品的评价列表
     */
    @GetMapping("/goods/{goodsId}")
    public ResultVO<List<GoodsReviewVO>> getReviewsByGoods(
        @PathVariable Long goodsId,
        @RequestParam(defaultValue = "1") Integer current,
        @RequestParam(defaultValue = "10") Integer size
    ) {
        List<GoodsReviewVO> reviews = reviewService.getReviewsByGoodsId(goodsId, current, size);
        return ResultVO.success(reviews);
    }
    
    /**
     * 获取用户的评价列表
     */
    @GetMapping("/my")
    public ResultVO<List<GoodsReviewVO>> getMyReviews() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        List<GoodsReviewVO> reviews = reviewService.getReviewsByUserId(userId);
        return ResultVO.success(reviews);
    }
    
    /**
     * 获取评价详情
     */
    @GetMapping("/{reviewId}")
    public ResultVO<GoodsReviewVO> getReviewDetail(@PathVariable Long reviewId) {
        GoodsReviewVO review = reviewService.getReviewById(reviewId);
        if (review == null) {
            return ResultVO.error("评价不存在");
        }
        return ResultVO.success(review);
    }
    
    /**
     * 删除评价
     */
    @DeleteMapping("/{reviewId}")
    public ResultVO<Void> deleteReview(@PathVariable Long reviewId) {
        reviewService.deleteReview(reviewId);
        return ResultVO.success("评价删除成功");
    }
}


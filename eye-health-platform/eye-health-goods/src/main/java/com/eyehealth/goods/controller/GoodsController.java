package com.eyehealth.goods.controller;

import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.goods.dto.GoodsQueryDTO;
import com.eyehealth.goods.entity.GoodsCategory;
import com.eyehealth.goods.service.GoodsCategoryService;
import com.eyehealth.goods.service.GoodsService;
import com.eyehealth.goods.vo.GoodsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商品控制器
 */
@RestController
@RequestMapping("/goods")
public class GoodsController {
    
    @Autowired
    private GoodsService goodsService;
    
    @Autowired
    private GoodsCategoryService goodsCategoryService;
    
    /**
     * 获取商品列表
     */
    @GetMapping("/list")
    public ResultVO<Map<String, Object>> getGoodsList(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false, defaultValue = "1") Integer current,
            @RequestParam(required = false, defaultValue = "10") Integer size) {
        try {
            GoodsQueryDTO queryDTO = new GoodsQueryDTO();
            queryDTO.setCategoryId(categoryId);
            if (keyword != null && !keyword.trim().isEmpty()) {
                queryDTO.setName(keyword);
            }
            queryDTO.setMinPrice(minPrice);
            queryDTO.setMaxPrice(maxPrice);
            
            List<GoodsVO> goodsList = goodsService.getGoodsList(queryDTO, current, size);
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", goodsList);
            result.put("total", goodsList.size());
            result.put("current", current);
            result.put("size", size);
            
            return ResultVO.success(result);
        } catch (Exception e) {
            return ResultVO.error("获取商品列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取商品评价列表（标准RESTful路径，必须在/{id}之前）
     */
    @GetMapping("/{goodsId}/reviews")
    public ResultVO<Map<String, Object>> getGoodsReviewsByGoodsId(
            @PathVariable Long goodsId,
            @RequestParam(required = false, defaultValue = "1") Integer current,
            @RequestParam(required = false, defaultValue = "10") Integer size) {
        try {
            // 暂时返回空列表，等评价功能实现后再完善
            Map<String, Object> result = new HashMap<>();
            result.put("list", java.util.Collections.emptyList());
            result.put("total", 0);
            result.put("current", current);
            result.put("size", size);
            return ResultVO.success(result);
        } catch (Exception e) {
            System.err.println("获取商品评价列表失败: " + e.getMessage());
            e.printStackTrace();
            return ResultVO.error("获取商品评价列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取商品详情
     */
    @GetMapping("/{id}")
    public ResultVO<GoodsVO> getGoodsDetail(@PathVariable Long id) {
        try {
            GoodsVO goodsVO = goodsService.getGoodsDetail(id);
            if (goodsVO == null) {
                return ResultVO.error("商品不存在");
            }
            return ResultVO.success(goodsVO);
        } catch (Exception e) {
            return ResultVO.error("获取商品详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取推荐商品
     */
    @GetMapping("/recommend")
    public ResultVO<List<GoodsVO>> getRecommendGoods(
            @RequestParam(required = false, defaultValue = "6") Integer limit) {
        try {
            List<GoodsVO> goodsList = goodsService.getRecommendGoods(limit);
            return ResultVO.success(goodsList);
        } catch (Exception e) {
            System.err.println("获取推荐商品失败: " + e.getMessage());
            e.printStackTrace();
            return ResultVO.error("获取推荐商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 搜索商品
     */
    @GetMapping("/search")
    public ResultVO<Map<String, Object>> searchGoods(
            @RequestParam String keyword,
            @RequestParam(required = false, defaultValue = "1") Integer current,
            @RequestParam(required = false, defaultValue = "10") Integer size) {
        try {
            List<GoodsVO> goodsList = goodsService.searchGoods(keyword, current, size);
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", goodsList);
            result.put("total", goodsList.size());
            result.put("current", current);
            result.put("size", size);
            
            return ResultVO.success(result);
        } catch (Exception e) {
            return ResultVO.error("搜索商品失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取商品分类列表
     */
    @GetMapping("/categories/list")
    public ResultVO<List<GoodsCategory>> getCategoryList() {
        try {
            System.out.println("开始获取商品分类列表...");
            List<GoodsCategory> categoryList = goodsCategoryService.getCategoryList();
            System.out.println("获取到分类数量: " + (categoryList != null ? categoryList.size() : 0));
            if (categoryList == null) {
                categoryList = java.util.Collections.emptyList();
            }
            return ResultVO.success(categoryList);
        } catch (Exception e) {
            System.err.println("获取商品分类失败: " + e.getMessage());
            e.printStackTrace();
            // 即使出错也返回空列表，而不是错误
            return ResultVO.success(java.util.Collections.emptyList());
        }
    }
    
    /**
     * 添加商品到收藏
     */
    @PostMapping("/favorites/add")
    public ResultVO<Void> addToFavorites(@RequestParam Long goodsId) {
        Long userId = com.eyehealth.common.context.UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        try {
            goodsService.addToFavorites(userId, goodsId);
            return ResultVO.success("收藏成功");
        } catch (Exception e) {
            System.err.println("添加收藏失败: " + e.getMessage());
            e.printStackTrace();
            return ResultVO.error("添加收藏失败: " + e.getMessage());
        }
    }
    
    /**
     * 从收藏中移除商品
     */
    @DeleteMapping("/favorites/remove")
    public ResultVO<Void> removeFromFavorites(@RequestParam Long goodsId) {
        Long userId = com.eyehealth.common.context.UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        try {
            goodsService.removeFromFavorites(userId, goodsId);
            return ResultVO.success("取消收藏成功");
        } catch (Exception e) {
            System.err.println("取消收藏失败: " + e.getMessage());
            e.printStackTrace();
            return ResultVO.error("取消收藏失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户收藏列表
     */
    @GetMapping("/favorites")
    public ResultVO<List<GoodsVO>> getUserFavorites() {
        Long userId = com.eyehealth.common.context.UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        try {
            List<GoodsVO> favorites = goodsService.getUserFavorites(userId);
            return ResultVO.success(favorites);
        } catch (Exception e) {
            System.err.println("获取收藏列表失败: " + e.getMessage());
            e.printStackTrace();
            return ResultVO.error("获取收藏列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查商品是否已收藏
     */
    @GetMapping("/favorites/{goodsId}/status")
    public ResultVO<Boolean> checkFavoriteStatus(@PathVariable Long goodsId) {
        Long userId = com.eyehealth.common.context.UserContext.getUserId();
        if (userId == null) {
            // 未登录状态下，默认未收藏
            return ResultVO.success(false);
        }
        try {
            boolean isFavorite = goodsService.isFavorite(userId, goodsId);
            return ResultVO.success(isFavorite);
        } catch (Exception e) {
            System.err.println("检查收藏状态失败: " + e.getMessage());
            e.printStackTrace();
            // 检查失败也默认未收藏
            return ResultVO.success(false);
        }
    }
    
    /**
     * 获取商品评价列表（兼容前端路径）
     */
    @GetMapping("/review/goods/{goodsId}")
    public ResultVO<Map<String, Object>> getGoodsReviews(
            @PathVariable Long goodsId,
            @RequestParam(required = false, defaultValue = "1") Integer current,
            @RequestParam(required = false, defaultValue = "10") Integer size) {
        try {
            // 暂时返回空列表，等评价功能实现后再完善
            Map<String, Object> result = new HashMap<>();
            result.put("list", java.util.Collections.emptyList());
            result.put("total", 0);
            result.put("current", current);
            result.put("size", size);
            return ResultVO.success(result);
        } catch (Exception e) {
            System.err.println("获取商品评价列表失败: " + e.getMessage());
            e.printStackTrace();
            return ResultVO.error("获取商品评价列表失败: " + e.getMessage());
        }
    }
    
}


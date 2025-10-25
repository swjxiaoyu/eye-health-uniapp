package com.eyehealth.goods.controller;

import com.eyehealth.common.context.UserContext;
import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.goods.dto.GoodsQueryDTO;
import com.eyehealth.goods.service.GoodsService;
import com.eyehealth.goods.vo.GoodsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品控制器
 */
@RestController
@RequestMapping("/goods")
public class GoodsController {
    
    @Autowired
    private GoodsService goodsService;
    
    /**
     * 分页查询商品
     */
    @GetMapping("/list")
    public ResultVO<List<GoodsVO>> getGoodsList(GoodsQueryDTO queryDTO,
                                                @RequestParam(defaultValue = "1") Integer current,
                                                @RequestParam(defaultValue = "10") Integer size) {
        List<GoodsVO> goodsList = goodsService.getGoodsList(queryDTO, current, size);
        return ResultVO.success(goodsList);
    }
    
    /**
     * 获取商品详情
     */
    @GetMapping("/{id}")
    public ResultVO<GoodsVO> getGoodsDetail(@PathVariable Long id) {
        GoodsVO goodsVO = goodsService.getGoodsDetail(id);
        return ResultVO.success(goodsVO);
    }
    
    /**
     * 获取推荐商品
     */
    @GetMapping("/recommend")
    public ResultVO<List<GoodsVO>> getRecommendGoods(@RequestParam(defaultValue = "6") Integer limit) {
        List<GoodsVO> goodsList = goodsService.getRecommendGoods(limit);
        return ResultVO.success(goodsList);
    }
    
    /**
     * 搜索商品
     */
    @GetMapping("/search")
    public ResultVO<List<GoodsVO>> searchGoods(@RequestParam String keyword,
                                              @RequestParam(defaultValue = "1") Integer current,
                                              @RequestParam(defaultValue = "10") Integer size) {
        List<GoodsVO> goodsList = goodsService.searchGoods(keyword, current, size);
        return ResultVO.success(goodsList);
    }
    
    /**
     * 根据分类获取商品
     */
    @GetMapping("/category/{categoryId}")
    public ResultVO<List<GoodsVO>> getGoodsByCategory(@PathVariable Long categoryId,
                                                     @RequestParam(defaultValue = "1") Integer current,
                                                     @RequestParam(defaultValue = "10") Integer size) {
        List<GoodsVO> goodsList = goodsService.getGoodsByCategory(categoryId, current, size);
        return ResultVO.success(goodsList);
    }
    
    /**
     * 获取用户收藏的商品列表
     */
    @GetMapping("/favorites")
    public ResultVO<List<GoodsVO>> getUserFavorites() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        List<GoodsVO> favorites = goodsService.getUserFavorites(userId);
        return ResultVO.success(favorites);
    }
    
    /**
     * 添加商品到收藏
     */
    @PostMapping("/favorites/{goodsId}")
    public ResultVO<String> addToFavorites(@PathVariable Long goodsId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        try {
            goodsService.addToFavorites(userId, goodsId);
            return ResultVO.success("添加收藏成功");
        } catch (Exception e) {
            return ResultVO.error(e.getMessage());
        }
    }
    
    /**
     * 从收藏中移除商品
     */
    @DeleteMapping("/favorites/{goodsId}")
    public ResultVO<String> removeFromFavorites(@PathVariable Long goodsId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        try {
            goodsService.removeFromFavorites(userId, goodsId);
            return ResultVO.success("取消收藏成功");
        } catch (Exception e) {
            return ResultVO.error(e.getMessage());
        }
    }
    
    /**
     * 检查商品是否已收藏
     */
    @GetMapping("/favorites/{goodsId}/status")
    public ResultVO<Boolean> isFavorite(@PathVariable Long goodsId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return ResultVO.error("未登录或登录已过期");
        }
        
        boolean isFavorite = goodsService.isFavorite(userId, goodsId);
        return ResultVO.success(isFavorite);
    }
}


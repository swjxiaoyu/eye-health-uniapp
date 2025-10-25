package com.eyehealth.goods.service;

import com.eyehealth.goods.dto.GoodsQueryDTO;
import com.eyehealth.goods.vo.GoodsVO;

import java.util.List;

/**
 * 商品服务接口
 */
public interface GoodsService {
    
    /**
     * 分页查询商品
     */
    List<GoodsVO> getGoodsList(GoodsQueryDTO queryDTO, Integer current, Integer size);
    
    /**
     * 获取商品详情
     */
    GoodsVO getGoodsDetail(Long goodsId);
    
    /**
     * 获取推荐商品
     */
    List<GoodsVO> getRecommendGoods(Integer limit);
    
    /**
     * 搜索商品
     */
    List<GoodsVO> searchGoods(String keyword, Integer current, Integer size);
    
    /**
     * 根据分类获取商品
     */
    List<GoodsVO> getGoodsByCategory(Long categoryId, Integer current, Integer size);
    
    /**
     * 更新商品销量
     */
    void updateSales(Long goodsId, Integer quantity);
    
    /**
     * 添加商品到收藏
     */
    void addToFavorites(Long userId, Long goodsId);
    
    /**
     * 从收藏中移除商品
     */
    void removeFromFavorites(Long userId, Long goodsId);
    
    /**
     * 获取用户收藏的商品列表
     */
    List<GoodsVO> getUserFavorites(Long userId);
    
    /**
     * 检查商品是否已收藏
     */
    boolean isFavorite(Long userId, Long goodsId);
}


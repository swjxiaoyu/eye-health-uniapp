package com.eyehealth.goods.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eyehealth.goods.dto.GoodsQueryDTO;
import com.eyehealth.goods.entity.Goods;
import com.eyehealth.goods.vo.GoodsVO;

import java.util.List;

/**
 * 商品服务接口
 */
public interface GoodsService extends IService<Goods> {
    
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
}


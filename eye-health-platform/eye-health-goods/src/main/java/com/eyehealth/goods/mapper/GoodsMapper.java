package com.eyehealth.goods.mapper;

import com.eyehealth.goods.dto.GoodsQueryDTO;
import com.eyehealth.goods.entity.Goods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品Mapper接口
 */
@Mapper
public interface GoodsMapper {
    
    /**
     * 根据ID查询商品
     */
    Goods selectById(@Param("id") Long id);
    
    /**
     * 分页查询商品列表
     */
    List<Goods> selectGoodsList(@Param("queryDTO") GoodsQueryDTO queryDTO, 
                               @Param("offset") int offset, 
                               @Param("size") int size);
    
    /**
     * 查询推荐商品
     */
    List<Goods> selectRecommendGoods(@Param("limit") int limit);
    
    /**
     * 搜索商品
     */
    List<Goods> searchGoods(@Param("keyword") String keyword, 
                           @Param("offset") int offset, 
                           @Param("size") int size);
    
    /**
     * 根据分类查询商品
     */
    List<Goods> selectByCategory(@Param("categoryId") Long categoryId, 
                               @Param("offset") int offset, 
                               @Param("size") int size);
    
    /**
     * 更新商品销量
     */
    int updateSales(@Param("goodsId") Long goodsId, @Param("quantity") Integer quantity);
    
    /**
     * 根据ID列表查询商品
     */
    List<Goods> selectByIds(@Param("ids") List<Long> ids);
}


package com.eyehealth.goods.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eyehealth.goods.dto.GoodsQueryDTO;
import com.eyehealth.goods.entity.Goods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GoodsMapper extends BaseMapper<Goods> {

    /**
     * 查询商品列表
     */
    List<Goods> selectGoodsList(@Param("queryDTO") GoodsQueryDTO queryDTO, 
                                 @Param("offset") Integer offset, 
                                 @Param("size") Integer size);

    /**
     * 查询推荐商品
     */
    List<Goods> selectRecommendGoods(@Param("limit") Integer limit);

    /**
     * 搜索商品
     */
    List<Goods> searchGoods(@Param("keyword") String keyword, 
                           @Param("offset") Integer offset, 
                           @Param("size") Integer size);

    /**
     * 根据分类查询商品
     */
    List<Goods> selectByCategory(@Param("categoryId") Long categoryId, 
                                @Param("offset") Integer offset, 
                                @Param("size") Integer size);

    /**
     * 更新商品销量
     */
    void updateSales(@Param("goodsId") Long goodsId, @Param("quantity") Integer quantity);

    /**
     * 根据ID列表查询商品
     */
    List<Goods> selectByIds(@Param("goodsIds") List<Long> goodsIds);
}








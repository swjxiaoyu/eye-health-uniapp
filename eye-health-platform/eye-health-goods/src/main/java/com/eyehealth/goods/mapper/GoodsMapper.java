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
     * 统计商品数量（与 selectGoodsList 过滤条件一致）
     */
    int countGoods(@Param("queryDTO") GoodsQueryDTO queryDTO);
    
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

    /**
     * 管理端 - 全量商品总数
     */
    int countAll();

    /**
     * 新增商品
     */
    int insert(Goods goods);

    /**
     * 更新商品
     */
    int updateById(Goods goods);

    /**
     * 逻辑删除商品
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 库存预警商品数（库存小于指定数量）
     */
    int countLowStock(@Param("threshold") int threshold);
    
    /**
     * 热门商品TOP N（按销量）
     */
    List<Goods> selectTopSalesGoods(@Param("limit") int limit);
    
    /**
     * 商品分类销售统计
     */
    java.util.List<java.util.Map<String, Object>> selectCategorySalesStats();
    
    /**
     * 根据产品ID（区块链产品ID）查询商品
     */
    Goods selectByProductId(@Param("productId") String productId);
}


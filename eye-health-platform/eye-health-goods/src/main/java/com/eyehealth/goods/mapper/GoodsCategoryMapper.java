package com.eyehealth.goods.mapper;

import com.eyehealth.goods.entity.GoodsCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品分类Mapper接口
 */
@Mapper
public interface GoodsCategoryMapper {
    
    /**
     * 查询所有分类
     */
    List<GoodsCategory> selectAll();
    
    /**
     * 根据父分类ID查询子分类
     */
    List<GoodsCategory> selectByParentId(@Param("parentId") Long parentId);
}

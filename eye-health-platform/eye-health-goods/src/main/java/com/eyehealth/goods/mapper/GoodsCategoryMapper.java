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
    
    /**
     * 根据ID查询分类
     */
    GoodsCategory selectById(@Param("id") Long id);
    
    /**
     * 插入分类
     */
    int insert(GoodsCategory category);
    
    /**
     * 更新分类
     */
    int updateById(GoodsCategory category);
    
    /**
     * 删除分类（软删除）
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 后台管理：分页查询分类列表
     */
    List<GoodsCategory> selectList(@Param("keyword") String keyword,
                                    @Param("parentId") Long parentId,
                                    @Param("status") Integer status,
                                    @Param("offset") Integer offset,
                                    @Param("size") Integer size);
    
    /**
     * 后台管理：统计分类数量
     */
    int count(@Param("keyword") String keyword,
              @Param("parentId") Long parentId,
              @Param("status") Integer status);
}

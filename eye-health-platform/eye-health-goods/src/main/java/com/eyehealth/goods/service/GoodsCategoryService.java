package com.eyehealth.goods.service;

import com.eyehealth.goods.vo.GoodsCategoryVO;

import java.util.List;

/**
 * 商品分类服务接口
 */
public interface GoodsCategoryService {
    
    /**
     * 获取所有分类
     */
    List<GoodsCategoryVO> getCategoryList();
    
    /**
     * 获取一级分类
     */
    List<GoodsCategoryVO> getParentCategories();
    
    /**
     * 根据父分类获取子分类
     */
    List<GoodsCategoryVO> getChildrenCategories(Long parentId);
}

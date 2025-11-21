package com.eyehealth.goods.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eyehealth.goods.entity.GoodsCategory;

import java.util.List;

/**
 * 商品分类服务接口
 */
public interface GoodsCategoryService extends IService<GoodsCategory> {
    
    /**
     * 获取所有启用的分类列表
     * @return 分类列表
     */
    List<GoodsCategory> getCategoryList();
}







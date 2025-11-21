package com.eyehealth.goods.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eyehealth.goods.entity.GoodsCategory;
import com.eyehealth.goods.mapper.GoodsCategoryMapper;
import com.eyehealth.goods.service.GoodsCategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品分类服务实现类
 */
@Service
public class GoodsCategoryServiceImpl extends ServiceImpl<GoodsCategoryMapper, GoodsCategory> implements GoodsCategoryService {
    
    @Override
    public List<GoodsCategory> getCategoryList() {
        try {
            LambdaQueryWrapper<GoodsCategory> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(GoodsCategory::getStatus, 1)
                    .eq(GoodsCategory::getDeleted, 0)
                    .orderByAsc(GoodsCategory::getSortOrder)
                    .orderByAsc(GoodsCategory::getId);
            List<GoodsCategory> categories = list(queryWrapper);
            System.out.println("查询到分类数量: " + (categories != null ? categories.size() : 0));
            return categories != null ? categories : java.util.Collections.emptyList();
        } catch (Exception e) {
            System.err.println("获取分类列表异常: " + e.getMessage());
            e.printStackTrace();
            return java.util.Collections.emptyList();
        }
    }
}


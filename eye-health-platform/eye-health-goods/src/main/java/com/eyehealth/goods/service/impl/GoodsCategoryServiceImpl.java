package com.eyehealth.goods.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.eyehealth.common.constant.CommonConstant;
import com.eyehealth.goods.entity.GoodsCategory;
import com.eyehealth.goods.mapper.GoodsCategoryMapper;
import com.eyehealth.goods.service.GoodsCategoryService;
import com.eyehealth.goods.vo.GoodsCategoryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品分类服务实现类
 */
@Service
public class GoodsCategoryServiceImpl implements GoodsCategoryService {
    
    @Autowired
    private GoodsCategoryMapper goodsCategoryMapper;
    
    @Override
    public List<GoodsCategoryVO> getCategoryList() {
        List<GoodsCategory> categoryList = goodsCategoryMapper.selectAll();
        return categoryList.stream()
                .filter(category -> CommonConstant.CATEGORY_STATUS_ENABLED.equals(category.getStatus()))
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<GoodsCategoryVO> getParentCategories() {
        List<GoodsCategory> categoryList = goodsCategoryMapper.selectByParentId(0L);
        return categoryList.stream()
                .filter(category -> CommonConstant.CATEGORY_STATUS_ENABLED.equals(category.getStatus()))
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<GoodsCategoryVO> getChildrenCategories(Long parentId) {
        List<GoodsCategory> categoryList = goodsCategoryMapper.selectByParentId(parentId);
        return categoryList.stream()
                .filter(category -> CommonConstant.CATEGORY_STATUS_ENABLED.equals(category.getStatus()))
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    /**
     * 转换为VO
     */
    private GoodsCategoryVO convertToVO(GoodsCategory category) {
        GoodsCategoryVO categoryVO = new GoodsCategoryVO();
        BeanUtil.copyProperties(category, categoryVO);
        return categoryVO;
    }
}

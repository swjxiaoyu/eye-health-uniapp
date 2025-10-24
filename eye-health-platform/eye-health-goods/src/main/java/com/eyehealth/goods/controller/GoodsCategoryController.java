package com.eyehealth.goods.controller;

import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.goods.service.GoodsCategoryService;
import com.eyehealth.goods.vo.GoodsCategoryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品分类控制器
 */
@RestController
@RequestMapping("/goods/categories")
public class GoodsCategoryController {
    
    @Autowired
    private GoodsCategoryService goodsCategoryService;
    
    /**
     * 获取所有分类
     */
    @GetMapping("/list")
    public ResultVO<List<GoodsCategoryVO>> getCategoryList() {
        List<GoodsCategoryVO> categoryList = goodsCategoryService.getCategoryList();
        return ResultVO.success(categoryList);
    }
    
    /**
     * 获取一级分类
     */
    @GetMapping("/parent")
    public ResultVO<List<GoodsCategoryVO>> getParentCategories() {
        List<GoodsCategoryVO> categoryList = goodsCategoryService.getParentCategories();
        return ResultVO.success(categoryList);
    }
    
    /**
     * 根据父分类获取子分类
     */
    @GetMapping("/children/{parentId}")
    public ResultVO<List<GoodsCategoryVO>> getChildrenCategories(@PathVariable Long parentId) {
        List<GoodsCategoryVO> categoryList = goodsCategoryService.getChildrenCategories(parentId);
        return ResultVO.success(categoryList);
    }
}

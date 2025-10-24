package com.eyehealth.goods.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eyehealth.common.constant.CommonConstant;
import com.eyehealth.goods.dto.GoodsQueryDTO;
import com.eyehealth.goods.entity.Goods;
import com.eyehealth.goods.entity.GoodsCategory;
import com.eyehealth.goods.mapper.GoodsMapper;
import com.eyehealth.goods.service.GoodsService;
import com.eyehealth.goods.vo.GoodsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品服务实现类
 */
@Service
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods> implements GoodsService {
    
    @Autowired
    private GoodsMapper goodsMapper;
    
    @Override
    public List<GoodsVO> getGoodsList(GoodsQueryDTO queryDTO, Integer current, Integer size) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        
        // 商品名称搜索
        if (StrUtil.isNotBlank(queryDTO.getName())) {
            wrapper.like(Goods::getName, queryDTO.getName());
        }
        
        // 分类筛选
        if (queryDTO.getCategoryId() != null) {
            wrapper.eq(Goods::getCategoryId, queryDTO.getCategoryId());
        }
        
        // 价格范围筛选
        if (queryDTO.getMinPrice() != null) {
            wrapper.ge(Goods::getPrice, queryDTO.getMinPrice());
        }
        if (queryDTO.getMaxPrice() != null) {
            wrapper.le(Goods::getPrice, queryDTO.getMaxPrice());
        }
        
        // 状态筛选
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Goods::getStatus, queryDTO.getStatus());
        } else {
            wrapper.eq(Goods::getStatus, CommonConstant.GOODS_STATUS_ON_SALE);
        }
        
        // 排序
        if (StrUtil.isNotBlank(queryDTO.getOrderBy())) {
            if ("price".equals(queryDTO.getOrderBy())) {
                if ("asc".equals(queryDTO.getOrderDirection())) {
                    wrapper.orderByAsc(Goods::getPrice);
                } else {
                    wrapper.orderByDesc(Goods::getPrice);
                }
            } else if ("sales".equals(queryDTO.getOrderBy())) {
                wrapper.orderByDesc(Goods::getSales);
            }
        } else {
            wrapper.orderByDesc(Goods::getCreatedTime);
        }
        
        List<Goods> goodsList = list(wrapper);
        return goodsList.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    @Override
    public GoodsVO getGoodsDetail(Long goodsId) {
        Goods goods = getById(goodsId);
        if (goods == null) {
            return null;
        }
        return convertToVO(goods);
    }
    
    @Override
    public List<GoodsVO> getRecommendGoods(Integer limit) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getStatus, CommonConstant.GOODS_STATUS_ON_SALE)
               .orderByDesc(Goods::getSales)
               .last("LIMIT " + limit);
        
        List<Goods> goodsList = list(wrapper);
        return goodsList.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    @Override
    public List<GoodsVO> searchGoods(String keyword, Integer current, Integer size) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Goods::getName, keyword)
               .or()
               .like(Goods::getDescription, keyword)
               .eq(Goods::getStatus, CommonConstant.GOODS_STATUS_ON_SALE)
               .orderByDesc(Goods::getSales);
        
        List<Goods> goodsList = list(wrapper);
        return goodsList.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    @Override
    public List<GoodsVO> getGoodsByCategory(Long categoryId, Integer current, Integer size) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getCategoryId, categoryId)
               .eq(Goods::getStatus, CommonConstant.GOODS_STATUS_ON_SALE)
               .orderByDesc(Goods::getCreatedTime);
        
        List<Goods> goodsList = list(wrapper);
        return goodsList.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    /**
     * 转换为VO
     */
    private GoodsVO convertToVO(Goods goods) {
        GoodsVO goodsVO = new GoodsVO();
        BeanUtil.copyProperties(goods, goodsVO);
        
        // TODO: 设置分类名称
        // goodsVO.setCategoryName(categoryService.getCategoryName(goods.getCategoryId()));
        
        return goodsVO;
    }
}


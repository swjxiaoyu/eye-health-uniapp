package com.eyehealth.goods.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.eyehealth.common.constant.CommonConstant;
import com.eyehealth.goods.dto.GoodsQueryDTO;
import com.eyehealth.goods.entity.Goods;
import com.eyehealth.goods.mapper.GoodsMapper;
import com.eyehealth.goods.service.GoodsService;
import com.eyehealth.goods.vo.GoodsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品服务实现类
 */
@Service
public class GoodsServiceImpl implements GoodsService {
    
    @Autowired
    private GoodsMapper goodsMapper;
    
    @Override
    public List<GoodsVO> getGoodsList(GoodsQueryDTO queryDTO, Integer current, Integer size) {
        // 设置默认值
        if (queryDTO == null) {
            queryDTO = new GoodsQueryDTO();
        }
        if (current == null || current < 1) {
            current = 1;
        }
        if (size == null || size < 1) {
            size = 10;
        }
        
        // 设置默认状态为上架
        if (queryDTO.getStatus() == null) {
            queryDTO.setStatus(CommonConstant.GOODS_STATUS_ON_SALE);
        }
        
        // 计算偏移量
        int offset = (current - 1) * size;
        
        // 调用Mapper查询
        List<Goods> goodsList = goodsMapper.selectGoodsList(queryDTO, offset, size);
        return goodsList.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    @Override
    public GoodsVO getGoodsDetail(Long goodsId) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            return null;
        }
        return convertToVO(goods);
    }
    
    @Override
    public List<GoodsVO> getRecommendGoods(Integer limit) {
        if (limit == null || limit < 1) {
            limit = 6;
        }
        
        List<Goods> goodsList = goodsMapper.selectRecommendGoods(limit);
        return goodsList.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    @Override
    public List<GoodsVO> searchGoods(String keyword, Integer current, Integer size) {
        if (current == null || current < 1) {
            current = 1;
        }
        if (size == null || size < 1) {
            size = 10;
        }
        
        int offset = (current - 1) * size;
        List<Goods> goodsList = goodsMapper.searchGoods(keyword, offset, size);
        return goodsList.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    @Override
    public List<GoodsVO> getGoodsByCategory(Long categoryId, Integer current, Integer size) {
        if (current == null || current < 1) {
            current = 1;
        }
        if (size == null || size < 1) {
            size = 10;
        }
        
        int offset = (current - 1) * size;
        List<Goods> goodsList = goodsMapper.selectByCategory(categoryId, offset, size);
        return goodsList.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    /**
     * 转换为VO
     */
    private GoodsVO convertToVO(Goods goods) {
        GoodsVO goodsVO = new GoodsVO();
        BeanUtil.copyProperties(goods, goodsVO);
        
        // 处理图片JSON
        if (StrUtil.isNotBlank(goods.getImages())) {
            try {
                // 处理JSON格式的图片数据
                String imagesStr = goods.getImages();
                
                // 如果是JSON数组格式 ["url1", "url2"]
                if (imagesStr.startsWith("[") && imagesStr.endsWith("]")) {
                    // 简单的JSON解析，提取URL
                    String[] imageArray = imagesStr.replaceAll("\\[|\\]|\"", "").split(",");
                    List<String> imageList = new ArrayList<>();
                    for (String img : imageArray) {
                        imageList.add(img.trim());
                    }
                    goodsVO.setImages(imageList);
                    
                    // 设置第一张图片作为主图
                    if (!imageList.isEmpty()) {
                        goodsVO.setImage(imageList.get(0));
                    }
                } else {
                    // 如果是逗号分隔的字符串
                    String[] imageArray = imagesStr.split(",");
                    List<String> imageList = new ArrayList<>();
                    for (String img : imageArray) {
                        imageList.add(img.trim());
                    }
                    goodsVO.setImages(imageList);
                    
                    // 设置第一张图片作为主图
                    if (!imageList.isEmpty()) {
                        goodsVO.setImage(imageList.get(0));
                    }
                }
            } catch (Exception e) {
                // 解析失败，使用原始字符串
                goodsVO.setImages(List.of(goods.getImages()));
                goodsVO.setImage(goods.getImages());
            }
        }
        
        // 处理规格参数JSON
        if (StrUtil.isNotBlank(goods.getSpecifications())) {
            try {
                // 这里可以解析JSON字符串为Object
                // 暂时保持原样
                goodsVO.setSpecifications(goods.getSpecifications());
            } catch (Exception e) {
                goodsVO.setSpecifications(goods.getSpecifications());
            }
        }
        
        // TODO: 设置分类名称
        // goodsVO.setCategoryName(categoryService.getCategoryName(goods.getCategoryId()));
        
        return goodsVO;
    }
}


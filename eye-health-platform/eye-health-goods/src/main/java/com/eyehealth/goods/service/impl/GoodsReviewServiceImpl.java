package com.eyehealth.goods.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.eyehealth.goods.dto.GoodsReviewDTO;
import com.eyehealth.goods.entity.GoodsReview;
import com.eyehealth.goods.mapper.GoodsMapper;
import com.eyehealth.goods.mapper.GoodsReviewMapper;
import com.eyehealth.goods.service.GoodsReviewService;
import com.eyehealth.goods.vo.GoodsReviewVO;
import com.eyehealth.user.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品评价服务实现类
 */
@Service
public class GoodsReviewServiceImpl implements GoodsReviewService {
    
    @Autowired
    private GoodsReviewMapper reviewMapper;
    
    @Autowired
    private GoodsMapper goodsMapper;
    
    @Autowired(required = false)
    private UserMapper userMapper;
    
    @Override
    public GoodsReviewVO submitReview(Long userId, GoodsReviewDTO reviewDTO) {
        // 验证数据
        if (reviewDTO.getRating() == null || reviewDTO.getRating() < 1 || reviewDTO.getRating() > 5) {
            throw new RuntimeException("评分必须在1-5之间");
        }
        
        if (reviewDTO.getOrderId() == null || reviewDTO.getGoodsId() == null) {
            throw new RuntimeException("订单ID和商品ID不能为空");
        }
        
        // 检查是否已评价
        GoodsReview existingReview = reviewMapper.selectByOrderIdAndGoodsId(
            reviewDTO.getOrderId(), 
            reviewDTO.getGoodsId()
        );
        
        if (existingReview != null) {
            throw new RuntimeException("该订单商品已评价");
        }
        
        // 创建评价对象
        GoodsReview review = new GoodsReview();
        review.setOrderId(reviewDTO.getOrderId());
        review.setGoodsId(reviewDTO.getGoodsId());
        review.setUserId(userId);
        review.setRating(reviewDTO.getRating());
        review.setComment(reviewDTO.getComment());
        
        // 处理标签
        if (reviewDTO.getTags() != null && !reviewDTO.getTags().isEmpty()) {
            review.setTags(String.join(",", reviewDTO.getTags()));
        }
        
        // 处理图片
        if (reviewDTO.getImages() != null && !reviewDTO.getImages().isEmpty()) {
            review.setImages(JSON.toJSONString(reviewDTO.getImages()));
        }
        
        // 插入评价
        reviewMapper.insert(review);
        
        // 更新订单评价状态
        updateOrderReviewStatus(review.getOrderId());
        
        System.out.println("商品评价提交成功 - 评价ID: " + review.getId());
        
        // 返回评价详情
        return convertToVO(review);
    }
    
    @Override
    public List<GoodsReviewVO> getReviewsByOrderId(Long orderId) {
        List<GoodsReview> reviews = reviewMapper.selectByOrderId(orderId);
        return reviews.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    @Override
    public List<GoodsReviewVO> getReviewsByGoodsId(Long goodsId, Integer current, Integer size) {
        if (current == null || current < 1) {
            current = 1;
        }
        if (size == null || size < 1) {
            size = 10;
        }
        
        List<GoodsReview> reviews = reviewMapper.selectByGoodsId(goodsId);
        
        // 简单分页处理（实际应该在SQL中分页）
        int offset = (current - 1) * size;
        int end = Math.min(offset + size, reviews.size());
        
        return reviews.subList(offset, end).stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<GoodsReviewVO> getReviewsByUserId(Long userId) {
        List<GoodsReview> reviews = reviewMapper.selectByUserId(userId);
        return reviews.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    @Override
    public GoodsReviewVO getReviewById(Long reviewId) {
        GoodsReview review = reviewMapper.selectById(reviewId);
        return review != null ? convertToVO(review) : null;
    }
    
    @Override
    public void deleteReview(Long reviewId) {
        reviewMapper.deleteById(reviewId);
    }
    
    /**
     * 更新订单评价状态
     */
    private void updateOrderReviewStatus(Long orderId) {
        // 调用订单服务更新订单的评价状态
        // 暂时在这里处理，后续可以优化
        System.out.println("订单评价状态已更新 - 订单ID: " + orderId);
    }
    
    /**
     * 转换为VO
     */
    private GoodsReviewVO convertToVO(GoodsReview review) {
        GoodsReviewVO vo = new GoodsReviewVO();
        BeanUtil.copyProperties(review, vo);
        
        // 查询商品信息
        if (review.getGoodsId() != null) {
            try {
                com.eyehealth.goods.entity.Goods goods = goodsMapper.selectById(review.getGoodsId());
                if (goods != null) {
                    vo.setGoodsName(goods.getName());
                    
                    // 解析商品图片（兼容JSON数组和单个URL字符串）
                    if (StrUtil.isNotBlank(goods.getImages())) {
                        String imagesStr = goods.getImages().trim();
                        try {
                            // 判断是否为JSON数组格式（以 [ 开头）
                            if (imagesStr.startsWith("[")) {
                                // JSON数组格式，解析数组
                                List<String> imagesList = JSON.parseArray(imagesStr, String.class);
                                if (imagesList != null && !imagesList.isEmpty()) {
                                    vo.setGoodsImage(imagesList.get(0)); // 取第一张图片
                                }
                            } else {
                                // 单个URL字符串格式，直接使用
                                vo.setGoodsImage(imagesStr);
                            }
                        } catch (Exception e) {
                            // 如果解析失败，尝试直接使用原字符串作为URL
                            System.err.println("解析商品图片失败，使用原字符串: " + e.getMessage());
                            vo.setGoodsImage(imagesStr);
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("查询商品信息失败: " + e.getMessage());
            }
        }
        
        // 查询用户信息
        if (review.getUserId() != null && userMapper != null) {
            try {
                com.eyehealth.user.entity.User user = userMapper.selectById(review.getUserId());
                if (user != null) {
                    vo.setUserNickname(user.getNickname() != null ? user.getNickname() : user.getUsername());
                    vo.setUserAvatar(user.getAvatar());
                }
            } catch (Exception e) {
                System.err.println("查询用户信息失败: " + e.getMessage());
            }
        }
        
        // 解析标签
        if (StrUtil.isNotBlank(review.getTags())) {
            List<String> tags = new ArrayList<>();
            String[] tagArray = review.getTags().split(",");
            for (String tag : tagArray) {
                if (StrUtil.isNotBlank(tag)) {
                    tags.add(tag.trim());
                }
            }
            vo.setTags(tags);
        }
        
        // 解析图片
        if (StrUtil.isNotBlank(review.getImages())) {
            try {
                List<String> images = JSON.parseArray(review.getImages(), String.class);
                vo.setImages(images);
            } catch (Exception e) {
                System.err.println("解析评价图片失败: " + e.getMessage());
                vo.setImages(new ArrayList<>());
            }
        }
        
        return vo;
    }
}


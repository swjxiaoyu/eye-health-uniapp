package com.eyehealth.goods.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.eyehealth.common.constant.CommonConstant;
import com.eyehealth.goods.dto.GoodsQueryDTO;
import com.eyehealth.goods.entity.Goods;
import com.eyehealth.goods.entity.UserFavorite;
import com.eyehealth.goods.mapper.GoodsMapper;
import com.eyehealth.goods.mapper.UserFavoriteMapper;
import com.eyehealth.goods.service.GoodsService;
import com.eyehealth.goods.vo.GoodsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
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
    
    @Autowired
    private UserFavoriteMapper userFavoriteMapper;

    private RedisTemplate<String, Object> redisTemplate;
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
    
    @Override
    public void updateSales(Long goodsId, Integer quantity) {
        if (goodsId == null || quantity == null || quantity <= 0) {
            return;
        }
        
        try {
            // 更新商品销量
            goodsMapper.updateSales(goodsId, quantity);
            System.out.println("商品销量更新成功 - 商品ID: " + goodsId + ", 销量: " + quantity);
        } catch (Exception e) {
            System.err.println("更新商品销量失败 - 商品ID: " + goodsId + ", 错误: " + e.getMessage());
        }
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
    
    @Override
    public void addToFavorites(Long userId, Long goodsId) {
        if (userId == null || goodsId == null) {
            throw new RuntimeException("用户ID和商品ID不能为空");
        }
        
        // 检查商品是否存在
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            throw new RuntimeException("商品不存在");
        }
        
        // 检查是否已收藏
        UserFavorite existingFavorite = userFavoriteMapper.selectByUserIdAndGoodsId(userId, goodsId);
        if (existingFavorite != null) {
            throw new RuntimeException("商品已在收藏列表中");
        }
        
        // 添加收藏
        UserFavorite userFavorite = new UserFavorite();
        userFavorite.setUserId(userId);
        userFavorite.setGoodsId(goodsId);
        userFavorite.setType(1); // 1-商品
        userFavorite.setCreatedTime(LocalDateTime.now());
        userFavorite.setUpdatedTime(LocalDateTime.now());
        
        userFavoriteMapper.insert(userFavorite);
    }
    
    @Override
    public void removeFromFavorites(Long userId, Long goodsId) {
        if (userId == null || goodsId == null) {
            throw new RuntimeException("用户ID和商品ID不能为空");
        }
        
        int result = userFavoriteMapper.deleteByUserIdAndGoodsId(userId, goodsId);
        if (result == 0) {
            throw new RuntimeException("收藏记录不存在");
        }
    }
    
    @Override
    public List<GoodsVO> getUserFavorites(Long userId) {
        if (userId == null) {
            throw new RuntimeException("用户ID不能为空");
        }
        
        List<UserFavorite> favorites = userFavoriteMapper.selectByUserId(userId, 1); // 1-商品
        List<Long> goodsIds = favorites.stream()
                .map(UserFavorite::getGoodsId)
                .collect(Collectors.toList());
        
        if (goodsIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 根据商品ID列表查询商品信息
        List<Goods> goodsList = goodsMapper.selectByIds(goodsIds);
        return goodsList.stream().map(this::convertToVO).collect(Collectors.toList());
    }
    
    @Override
    public boolean isFavorite(Long userId, Long goodsId) {
        if (userId == null || goodsId == null) {
            return false;
        }
        
        UserFavorite favorite = userFavoriteMapper.selectByUserIdAndGoodsId(userId, goodsId);
        return favorite != null;
    }
}


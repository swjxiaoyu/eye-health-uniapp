package com.eyehealth.goods.mapper;

import com.eyehealth.goods.entity.UserFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户收藏Mapper接口
 */
@Mapper
public interface UserFavoriteMapper {
    
    /**
     * 插入收藏记录
     */
    int insert(UserFavorite userFavorite);
    
    /**
     * 根据用户ID和商品ID查询收藏记录
     */
    UserFavorite selectByUserIdAndGoodsId(@Param("userId") Long userId, @Param("goodsId") Long goodsId);
    
    /**
     * 根据用户ID查询收藏列表
     */
    List<UserFavorite> selectByUserId(@Param("userId") Long userId, @Param("type") Integer type);
    
    /**
     * 根据ID删除收藏记录
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 根据用户ID和商品ID删除收藏记录
     */
    int deleteByUserIdAndGoodsId(@Param("userId") Long userId, @Param("goodsId") Long goodsId);
    
    /**
     * 统计用户收藏数量
     */
    int countByUserId(@Param("userId") Long userId, @Param("type") Integer type);
}

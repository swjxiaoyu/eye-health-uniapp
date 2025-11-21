package com.eyehealth.goods.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eyehealth.goods.entity.UserFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserFavoriteMapper extends BaseMapper<UserFavorite> {

    /**
     * 根据用户ID和商品ID查询收藏
     */
    UserFavorite selectByUserIdAndGoodsId(@Param("userId") Long userId, @Param("goodsId") Long goodsId);

    /**
     * 根据用户ID查询收藏列表
     */
    List<UserFavorite> selectByUserId(@Param("userId") Long userId, @Param("type") Integer type);

    /**
     * 根据用户ID和商品ID删除收藏
     */
    void deleteByUserIdAndGoodsId(@Param("userId") Long userId, @Param("goodsId") Long goodsId);
}








package com.eyehealth.goods.mapper;

import com.eyehealth.goods.entity.Banner;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 轮播图Mapper接口
 */
@Mapper
public interface BannerMapper {
    
    /**
     * 插入轮播图
     */
    int insert(Banner banner);
    
    /**
     * 根据ID查询轮播图
     */
    Banner selectById(@Param("id") Long id);
    
    /**
     * 更新轮播图
     */
    int updateById(Banner banner);
    
    /**
     * 查询所有启用的轮播图（按排序顺序）
     */
    List<Banner> selectEnabledBanners();
    
    /**
     * 查询所有轮播图（包括禁用的）
     */
    List<Banner> selectAllBanners();
    
    /**
     * 根据ID删除轮播图（软删除）
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 增加点击次数
     */
    int incrementClickCount(@Param("id") Long id);
}










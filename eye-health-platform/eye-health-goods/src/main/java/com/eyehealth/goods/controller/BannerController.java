package com.eyehealth.goods.controller;

import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.goods.entity.Banner;
import com.eyehealth.goods.mapper.BannerMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 轮播图控制器
 */
@RestController
@RequestMapping("/banner")
public class BannerController {
    
    @Autowired
    private BannerMapper bannerMapper;
    
    /**
     * 获取所有启用的轮播图（前台接口）
     */
    @GetMapping("/list")
    public ResultVO<List<Banner>> getBannerList() {
        try {
            List<Banner> banners = bannerMapper.selectEnabledBanners();
            return ResultVO.success(banners);
        } catch (Exception e) {
            System.err.println("获取轮播图列表失败: " + e.getMessage());
            e.printStackTrace();
            return ResultVO.error("获取轮播图列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取轮播图详情
     */
    @GetMapping("/{id}")
    public ResultVO<Banner> getBannerById(@PathVariable Long id) {
        try {
            Banner banner = bannerMapper.selectById(id);
            if (banner == null) {
                return ResultVO.error("轮播图不存在");
            }
            return ResultVO.success(banner);
        } catch (Exception e) {
            System.err.println("获取轮播图详情失败: " + e.getMessage());
            e.printStackTrace();
            return ResultVO.error("获取轮播图详情失败: " + e.getMessage());
        }
    }
    
    /**
     * 点击轮播图（记录点击次数）
     */
    @PostMapping("/click/{id}")
    public ResultVO<Void> clickBanner(@PathVariable Long id) {
        try {
            Banner banner = bannerMapper.selectById(id);
            if (banner == null) {
                return ResultVO.error("轮播图不存在");
            }
            bannerMapper.incrementClickCount(id);
            return ResultVO.success("点击记录成功");
        } catch (Exception e) {
            System.err.println("记录点击失败: " + e.getMessage());
            e.printStackTrace();
            return ResultVO.error("记录点击失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有轮播图（后台管理接口）
     */
    @GetMapping("/admin/list")
    public ResultVO<List<Banner>> getAllBanners() {
        try {
            List<Banner> banners = bannerMapper.selectAllBanners();
            return ResultVO.success(banners);
        } catch (Exception e) {
            System.err.println("获取轮播图列表失败: " + e.getMessage());
            e.printStackTrace();
            return ResultVO.error("获取轮播图列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 创建轮播图（后台管理接口）
     */
    @PostMapping("/admin/create")
    public ResultVO<Banner> createBanner(@RequestBody Banner banner) {
        try {
            // 设置默认值
            if (banner.getStatus() == null) {
                banner.setStatus(1); // 默认启用
            }
            if (banner.getSortOrder() == null) {
                banner.setSortOrder(0);
            }
            if (banner.getClickCount() == null) {
                banner.setClickCount(0);
            }
            if (banner.getLinkType() == null) {
                banner.setLinkType(0); // 默认无链接
            }
            
            banner.setCreatedTime(LocalDateTime.now());
            banner.setUpdatedTime(LocalDateTime.now());
            banner.setDeleted(0);
            
            bannerMapper.insert(banner);
            return ResultVO.success("创建成功", banner);
        } catch (Exception e) {
            System.err.println("创建轮播图失败: " + e.getMessage());
            e.printStackTrace();
            return ResultVO.error("创建轮播图失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新轮播图（后台管理接口）
     */
    @PutMapping("/admin/update/{id}")
    public ResultVO<Banner> updateBanner(@PathVariable Long id, @RequestBody Banner banner) {
        try {
            Banner existingBanner = bannerMapper.selectById(id);
            if (existingBanner == null) {
                return ResultVO.error("轮播图不存在");
            }
            
            banner.setId(id);
            banner.setUpdatedTime(LocalDateTime.now());
            bannerMapper.updateById(banner);
            
            Banner updatedBanner = bannerMapper.selectById(id);
            return ResultVO.success("更新成功", updatedBanner);
        } catch (Exception e) {
            System.err.println("更新轮播图失败: " + e.getMessage());
            e.printStackTrace();
            return ResultVO.error("更新轮播图失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除轮播图（后台管理接口）
     */
    @DeleteMapping("/admin/delete/{id}")
    public ResultVO<Void> deleteBanner(@PathVariable Long id) {
        try {
            Banner banner = bannerMapper.selectById(id);
            if (banner == null) {
                return ResultVO.error("轮播图不存在");
            }
            
            bannerMapper.deleteById(id);
            return ResultVO.success("删除成功");
        } catch (Exception e) {
            System.err.println("删除轮播图失败: " + e.getMessage());
            e.printStackTrace();
            return ResultVO.error("删除轮播图失败: " + e.getMessage());
        }
    }
}










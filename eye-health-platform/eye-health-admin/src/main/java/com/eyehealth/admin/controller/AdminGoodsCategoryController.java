package com.eyehealth.admin.controller;

import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.goods.entity.GoodsCategory;
import com.eyehealth.goods.mapper.GoodsCategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台管理 - 商品分类管理
 */
@RestController
@RequestMapping("/admin/goods/categories")
public class AdminGoodsCategoryController {

    @Autowired
    private GoodsCategoryMapper goodsCategoryMapper;

    /**
     * 分页查询分类列表
     */
    @GetMapping
    public ResultVO<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long parentId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size
    ) {
        int current = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        int offset = (current - 1) * pageSize;

        List<GoodsCategory> records = goodsCategoryMapper.selectList(keyword, parentId, status, offset, pageSize);
        int total = goodsCategoryMapper.count(keyword, parentId, status);

        Map<String, Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", total);
        return ResultVO.success(data);
    }

    /**
     * 查看分类详情
     */
    @GetMapping("/{id}")
    public ResultVO<GoodsCategory> detail(@PathVariable Long id) {
        GoodsCategory category = goodsCategoryMapper.selectById(id);
        if (category == null) {
            return ResultVO.error("分类不存在");
        }
        return ResultVO.success(category);
    }

    /**
     * 创建分类
     */
    @PostMapping
    public ResultVO<GoodsCategory> create(@RequestBody GoodsCategory category) {
        // 设置默认值
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getLevel() == null) {
            category.setLevel(category.getParentId() == 0L ? 1 : 2);
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        if (category.getStatus() == null) {
            category.setStatus(1);
        }

        int rows = goodsCategoryMapper.insert(category);
        GoodsCategory saved = goodsCategoryMapper.selectById(category.getId());
        return ResultVO.success(rows > 0 ? "创建成功" : "创建失败", saved != null ? saved : category);
    }

    /**
     * 更新分类
     */
    @PutMapping("/{id}")
    public ResultVO<GoodsCategory> update(@PathVariable Long id, @RequestBody GoodsCategory category) {
        category.setId(id);
        int rows = goodsCategoryMapper.updateById(category);
        GoodsCategory saved = goodsCategoryMapper.selectById(id);
        return ResultVO.success(rows > 0 ? "更新成功" : "更新失败", saved != null ? saved : category);
    }

    /**
     * 删除分类（软删除）
     */
    @DeleteMapping("/{id}")
    public ResultVO<Void> delete(@PathVariable Long id) {
        int rows = goodsCategoryMapper.deleteById(id);
        return ResultVO.success(rows > 0 ? "删除成功" : "删除失败");
    }
}


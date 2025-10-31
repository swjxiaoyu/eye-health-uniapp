package com.eyehealth.admin.controller;

import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.goods.dto.GoodsQueryDTO;
import com.eyehealth.goods.entity.Goods;
import com.eyehealth.goods.mapper.GoodsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/goods")
public class AdminGoodsController {

    @Autowired
    private GoodsMapper goodsMapper;

    @GetMapping
    public ResultVO<Map<String,Object>> list(@RequestParam(required = false) String keyword,
                                            @RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "10") Integer size) {
        GoodsQueryDTO q = new GoodsQueryDTO();
        q.setName(keyword);
        int current = Math.max(1, page);
        int pageSize = Math.max(1, size);
        int offset = (current - 1) * pageSize;
        List<Goods> records = goodsMapper.selectGoodsList(q, offset, pageSize);
        int total = goodsMapper.countGoods(q);
        Map<String,Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", total);
        return ResultVO.success(data);
    }

    @GetMapping("/{id}")
    public ResultVO<Goods> detail(@PathVariable Long id){
        return ResultVO.success(goodsMapper.selectById(id));
    }
    
    @PostMapping
    public ResultVO<Goods> create(@RequestBody Goods goods){
        int rows = goodsMapper.insert(goods);
        Goods saved = goods.getId() != null ? goodsMapper.selectById(goods.getId()) : null;
        return ResultVO.success("创建" + (rows > 0 ? "成功" : "失败"), saved != null ? saved : goods);
    }

    @PutMapping("/{id}")
    public ResultVO<Goods> update(@PathVariable Long id, @RequestBody Goods goods){
        goods.setId(id);
        int rows = goodsMapper.updateById(goods);
        Goods saved = goodsMapper.selectById(id);
        return ResultVO.success("更新" + (rows > 0 ? "成功" : "失败"), saved != null ? saved : goods);
    }

    @DeleteMapping("/{id}")
    public ResultVO<Void> delete(@PathVariable Long id){
        goodsMapper.deleteById(id);
        return ResultVO.success("删除成功");
    }
}



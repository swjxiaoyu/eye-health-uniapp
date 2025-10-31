package com.eyehealth.admin.controller;

import com.eyehealth.common.vo.ResultVO;
import com.eyehealth.user.entity.User;
import com.eyehealth.user.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理后台 - 用户管理简单增删改查（基于注解）
 */
@RestController
@RequestMapping("/admin/users") // 全局 context-path=/api
public class AdminUserController {

    @Autowired
    private UserMapper userMapper;

    // 列表（分页+关键字）
    @GetMapping
    public ResultVO<Map<String, Object>> list(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size
    ) {
        int current = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;
        int offset = (current - 1) * pageSize;
        List<User> records = userMapper.searchUsers(keyword, offset, pageSize);
        int total = userMapper.countUsers(keyword);
        Map<String, Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", total);
        return ResultVO.success(data);
    }

    // 详情
    @GetMapping("/{id}")
    public ResultVO<User> detail(@PathVariable("id") Long id) {
        User user = userMapper.selectById(id);
        if (user == null) return ResultVO.error("用户不存在");
        return ResultVO.success(user);
    }

    // 新增（最简：仅必需字段）
    @PostMapping
    public ResultVO<User> create(@RequestBody User user) {
        userMapper.insert(user);
        return ResultVO.success("创建成功", user);
    }

    // 修改
    @PutMapping("/{id}")
    public ResultVO<User> update(@PathVariable("id") Long id, @RequestBody User user) {
        user.setId(id);
        userMapper.updateById(user);
        return ResultVO.success("更新成功", user);
    }

    // 删除（逻辑删除字段由全局配置管理）
    @DeleteMapping("/{id}")
    public ResultVO<Void> delete(@PathVariable("id") Long id) {
        User u = new User();
        u.setId(id);
        u.setDeleted(1);
        userMapper.updateById(u);
        return ResultVO.success("删除成功");
    }

    // 状态切换
    @PostMapping("/{id}/disable")
    public ResultVO<Void> disable(@PathVariable("id") Long id) {
        userMapper.updateStatus(id, 0);
        return ResultVO.success("已禁用");
    }

    @PostMapping("/{id}/enable")
    public ResultVO<Void> enable(@PathVariable("id") Long id) {
        userMapper.updateStatus(id, 1);
        return ResultVO.success("已启用");
    }
}



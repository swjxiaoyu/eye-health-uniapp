package com.eyehealth.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eyehealth.ai.entity.ChatHistory;
import com.eyehealth.ai.entity.ChatSession;
import com.eyehealth.ai.mapper.ChatHistoryMapper;
import com.eyehealth.ai.mapper.ChatSessionMapper;
import com.eyehealth.common.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台管理 - AI聊天记录管理
 */
@RestController
@RequestMapping("/admin/ai/chat")
public class AdminChatHistoryController {

    @Autowired
    private ChatHistoryMapper chatHistoryMapper;

    @Autowired
    private ChatSessionMapper chatSessionMapper;

    /**
     * 分页查询聊天会话列表
     */
    @GetMapping("/sessions")
    public ResultVO<Map<String, Object>> listSessions(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String sessionType,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size
    ) {
        int current = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;

        Page<ChatSession> pageObj = new Page<>(current, pageSize);
        LambdaQueryWrapper<ChatSession> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ChatSession::getDeleted, 0);

        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.and(wrapper -> wrapper
                    .like(ChatSession::getTitle, keyword)
                    .or()
                    .like(ChatSession::getId, keyword)
            );
        }
        if (userId != null) {
            queryWrapper.eq(ChatSession::getUserId, userId);
        }
        if (sessionType != null && !sessionType.trim().isEmpty()) {
            queryWrapper.eq(ChatSession::getSessionType, sessionType);
        }

        queryWrapper.orderByDesc(ChatSession::getLastMessageTime, ChatSession::getCreatedTime);

        Page<ChatSession> result = chatSessionMapper.selectPage(pageObj, queryWrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        return ResultVO.success(data);
    }

    /**
     * 查看会话详情
     */
    @GetMapping("/sessions/{id}")
    public ResultVO<ChatSession> sessionDetail(@PathVariable Long id) {
        ChatSession session = chatSessionMapper.selectById(id);
        if (session == null || session.getDeleted() == 1) {
            return ResultVO.error("会话不存在");
        }
        return ResultVO.success(session);
    }

    /**
     * 分页查询聊天记录列表
     */
    @GetMapping("/histories")
    public ResultVO<Map<String, Object>> listHistories(
            @RequestParam(required = false) Long sessionId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String messageType,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size
    ) {
        int current = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 10 : size;

        Page<ChatHistory> pageObj = new Page<>(current, pageSize);
        LambdaQueryWrapper<ChatHistory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ChatHistory::getDeleted, 0);

        if (sessionId != null) {
            queryWrapper.eq(ChatHistory::getSessionId, sessionId);
        }
        if (userId != null) {
            queryWrapper.eq(ChatHistory::getUserId, userId);
        }
        if (messageType != null && !messageType.trim().isEmpty()) {
            queryWrapper.eq(ChatHistory::getMessageType, messageType);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.like(ChatHistory::getContent, keyword);
        }

        queryWrapper.orderByDesc(ChatHistory::getCreatedTime);

        Page<ChatHistory> result = chatHistoryMapper.selectPage(pageObj, queryWrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        return ResultVO.success(data);
    }

    /**
     * 查看聊天记录详情
     */
    @GetMapping("/histories/{id}")
    public ResultVO<ChatHistory> historyDetail(@PathVariable Long id) {
        ChatHistory history = chatHistoryMapper.selectById(id);
        if (history == null || history.getDeleted() == 1) {
            return ResultVO.error("聊天记录不存在");
        }
        return ResultVO.success(history);
    }

    /**
     * 根据会话ID获取聊天记录
     */
    @GetMapping("/sessions/{sessionId}/histories")
    public ResultVO<Map<String, Object>> getHistoriesBySession(
            @PathVariable Long sessionId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "50") Integer size
    ) {
        int current = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 50 : size;

        Page<ChatHistory> pageObj = new Page<>(current, pageSize);
        LambdaQueryWrapper<ChatHistory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ChatHistory::getSessionId, sessionId)
                .eq(ChatHistory::getDeleted, 0)
                .orderByAsc(ChatHistory::getCreatedTime);

        Page<ChatHistory> result = chatHistoryMapper.selectPage(pageObj, queryWrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        return ResultVO.success(data);
    }

    /**
     * 删除会话（软删除）
     */
    @DeleteMapping("/sessions/{id}")
    public ResultVO<Void> deleteSession(@PathVariable Long id) {
        ChatSession session = chatSessionMapper.selectById(id);
        if (session == null) {
            return ResultVO.error("会话不存在");
        }
        session.setDeleted(1);
        int rows = chatSessionMapper.updateById(session);
        return ResultVO.success(rows > 0 ? "删除成功" : "删除失败");
    }
}


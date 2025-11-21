package com.eyehealth.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eyehealth.ai.entity.ChatHistory;

import java.util.List;
import java.util.Map;

/**
 * AI聊天记录服务接口
 */
public interface ChatHistoryService extends IService<ChatHistory> {

    /**
     * 保存用户消息
     */
    void saveUserMessage(Long userId, String content, Long sessionId);

    /**
     * 保存AI消息
     */
    void saveAiMessage(Long userId, String content, Long sessionId);

    /**
     * 获取用户聊天历史
     */
    List<ChatHistory> getUserChatHistory(Long userId, int limit);

    /**
     * 获取会话聊天历史
     */
    List<ChatHistory> getSessionChatHistory(Long sessionId);

    /**
     * 清空用户聊天历史
     */
    void clearUserChatHistory(Long userId);

    /**
     * 根据会话ID删除聊天记录
     */
    void deleteBySessionId(Long sessionId);

    /**
     * 保存聊天记录
     */
    void saveChatRecord(Long sessionId, String title, List<Map<String, Object>> messages, Long userId, String userName);
}


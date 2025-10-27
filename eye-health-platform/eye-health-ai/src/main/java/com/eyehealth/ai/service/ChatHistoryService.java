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
     * 保存AI回复
     */
    void saveAiMessage(Long userId, String content, Long sessionId);
    
    /**
     * 根据会话ID删除消息
     */
    void deleteBySessionId(Long sessionId);
    
    /**
     * 获取用户的聊天历史记录
     */
    List<ChatHistory> getUserChatHistory(Long userId, int limit);
    
    /**
     * 根据会话ID获取聊天记录
     */
    List<ChatHistory> getSessionChatHistory(Long sessionId);
    
    /**
     * 清空用户的聊天记录
     */
    void clearUserChatHistory(Long userId);
    
    /**
     * 批量保存聊天记录
     */
    void saveChatRecord(Long sessionId, String title, List<Map<String, Object>> messages, Long userId, String userName);
}


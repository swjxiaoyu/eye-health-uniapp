package com.eyehealth.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eyehealth.ai.entity.ChatSession;

import java.util.List;

/**
 * AI聊天会话服务接口
 */
public interface ChatSessionService extends IService<ChatSession> {
    
    /**
     * 创建新会话
     */
    ChatSession createSession(Long userId, String title, String sessionType);
    
    /**
     * 获取用户的会话列表
     */
    List<ChatSession> getUserSessions(Long userId, int limit);
    
    /**
     * 根据用户ID和会话类型查找现有会话
     */
    ChatSession findExistingSession(Long userId, String sessionType);
    
    /**
     * 更新会话的最后消息时间
     */
    void updateLastMessageTime(Long sessionId);
    
    /**
     * 增加会话的消息数量
     */
    void incrementMessageCount(Long sessionId);
    
    /**
     * 删除会话及其所有消息
     */
    void deleteSession(Long sessionId);
}

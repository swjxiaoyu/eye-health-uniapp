package com.eyehealth.ai.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eyehealth.ai.entity.ChatSession;

import java.util.List;
import java.util.Map;

/**
 * AI聊天会话服务接口
 */
public interface ChatSessionService extends IService<ChatSession> {

    /**
     * 创建会话
     */
    ChatSession createSession(Long userId, String title, String sessionType);

    /**
     * 获取用户会话列表
     */
    List<ChatSession> getUserSessions(Long userId, int limit);

    /**
     * 查找现有会话
     */
    ChatSession findExistingSession(Long userId, String sessionType);

    /**
     * 更新最后消息时间
     */
    void updateLastMessageTime(Long sessionId);

    /**
     * 增加消息计数
     */
    void incrementMessageCount(Long sessionId);

    /**
     * 删除会话
     */
    void deleteSession(Long sessionId);
}








package com.eyehealth.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eyehealth.ai.entity.ChatHistory;
import com.eyehealth.ai.entity.ChatSession;
import com.eyehealth.ai.mapper.ChatHistoryMapper;
import com.eyehealth.ai.service.ChatHistoryService;
import com.eyehealth.ai.service.ChatSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * AI聊天记录服务实现类
 */
@Service
public class ChatHistoryServiceImpl extends ServiceImpl<ChatHistoryMapper, ChatHistory> implements ChatHistoryService {

    @Autowired
    @Lazy
    private ChatSessionService chatSessionService;

    @Override
    public void saveUserMessage(Long userId, String content, Long sessionId) {
        System.out.println("ChatHistoryService.saveUserMessage 被调用");
        
        // 验证会话是否存在，如果不存在则创建
        Long validSessionId = validateAndCreateSession(userId, sessionId);
        
        ChatHistory chatHistory = new ChatHistory();
        chatHistory.setUserId(userId);
        chatHistory.setMessageType(ChatHistory.MESSAGE_TYPE_USER);
        chatHistory.setContent(content);
        chatHistory.setSessionId(validSessionId);
        System.out.println("准备保存到数据库: " + chatHistory);
        
        try {
            boolean result = save(chatHistory);
            System.out.println("保存结果: " + result + ", 生成的ID: " + chatHistory.getId());
            
            // 更新会话的最后消息时间和消息数量
            if (result) {
                chatSessionService.updateLastMessageTime(validSessionId);
                chatSessionService.incrementMessageCount(validSessionId);
            }
        } catch (Exception e) {
            System.err.println("保存用户消息失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("保存用户消息失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void saveAiMessage(Long userId, String content, Long sessionId) {
        System.out.println("ChatHistoryService.saveAiMessage 被调用");
        
        // 验证会话是否存在，如果不存在则创建
        Long validSessionId = validateAndCreateSession(userId, sessionId);
        
        ChatHistory chatHistory = new ChatHistory();
        chatHistory.setUserId(userId);
        chatHistory.setMessageType(ChatHistory.MESSAGE_TYPE_AI);
        chatHistory.setContent(content);
        chatHistory.setSessionId(validSessionId);
        System.out.println("准备保存到数据库: " + chatHistory);
        
        try {
            boolean result = save(chatHistory);
            System.out.println("保存结果: " + result + ", 生成的ID: " + chatHistory.getId());
            
            // 更新会话的最后消息时间和消息数量
            if (result) {
                chatSessionService.updateLastMessageTime(validSessionId);
                chatSessionService.incrementMessageCount(validSessionId);
            }
        } catch (Exception e) {
            System.err.println("保存AI消息失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("保存AI消息失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 验证会话是否存在，如果不存在则创建
     */
    private Long validateAndCreateSession(Long userId, Long sessionId) {
        if (sessionId != null) {
            // 检查会话是否存在
            ChatSession existingSession = chatSessionService.getById(sessionId);
            if (existingSession != null && existingSession.getUserId().equals(userId)) {
                return sessionId;
            }
        }
        
        // 如果会话不存在或无效，创建新会话
        System.out.println("会话不存在或无效，为用户创建新会话: userId=" + userId);
        ChatSession newSession = chatSessionService.createSession(userId, "新对话", ChatSession.SESSION_TYPE_CHAT);
        return newSession.getId();
    }

    @Override
    public List<ChatHistory> getUserChatHistory(Long userId, int limit) {
        QueryWrapper<ChatHistory> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("created_time");
        queryWrapper.last("LIMIT " + limit);
        return list(queryWrapper);
    }

    @Override
    public List<ChatHistory> getSessionChatHistory(Long sessionId) {
        QueryWrapper<ChatHistory> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("session_id", sessionId);
        queryWrapper.orderByAsc("created_time");
        return list(queryWrapper);
    }

    @Override
    public void clearUserChatHistory(Long userId) {
        QueryWrapper<ChatHistory> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        remove(queryWrapper);
    }

    @Override
    public void deleteBySessionId(Long sessionId) {
        QueryWrapper<ChatHistory> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("session_id", sessionId);
        remove(queryWrapper);
    }

    @Override
    public void saveChatRecord(Long sessionId, String title, List<Map<String, Object>> messages, Long userId, String userName) {
        try {
            System.out.println("保存聊天记录到数据库: sessionId=" + sessionId + ", userId=" + userId);
            
            // 验证会话是否存在，如果不存在则创建
            Long validSessionId = validateAndCreateSession(userId, sessionId);
            
            // 删除该会话的旧记录
            deleteBySessionId(validSessionId);
            
            // 保存新的聊天记录
            for (Map<String, Object> message : messages) {
                String messageType = (String) message.get("role");
                String content = (String) message.get("content");
                
                ChatHistory chatHistory = new ChatHistory();
                chatHistory.setUserId(userId);
                chatHistory.setSessionId(validSessionId);
                chatHistory.setContent(content);
                chatHistory.setMessageType(messageType);
               // chatHistory.setCreatedAt(LocalDateTime.now());
                
                save(chatHistory);
            }
            
            // 更新会话信息
            chatSessionService.updateLastMessageTime(validSessionId);
            chatSessionService.incrementMessageCount(validSessionId);
            
            System.out.println("聊天记录保存完成");
        } catch (Exception e) {
            System.err.println("保存聊天记录失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("保存聊天记录失败: " + e.getMessage(), e);
        }
    }
}
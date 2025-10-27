package com.eyehealth.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eyehealth.ai.entity.ChatHistory;
import com.eyehealth.ai.entity.ChatSession;
import com.eyehealth.ai.mapper.ChatHistoryMapper;
import com.eyehealth.ai.mapper.ChatSessionMapper;
import com.eyehealth.ai.service.ChatHistoryService;
import com.eyehealth.ai.service.ChatSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;

/**
 * AI聊天会话服务实现类
 */
@Service
public class ChatSessionServiceImpl extends ServiceImpl<ChatSessionMapper, ChatSession> implements ChatSessionService {
    
    @Autowired
    @Lazy
    private ChatHistoryService chatHistoryService;
    
    @Autowired
    private ChatHistoryMapper chatHistoryMapper;
    
    @Override
    public ChatSession createSession(Long userId, String title, String sessionType) {
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setTitle(title);
        session.setSessionType(sessionType);
        session.setLastMessageTime(new Date());
        session.setMessageCount(0);
        
        boolean result = save(session);
        if (result) {
            System.out.println("创建会话成功: " + session);
            return session;
        } else {
            System.out.println("创建会话失败");
            return null;
        }
    }
    
    @Override
    public List<ChatSession> getUserSessions(Long userId, int limit) {
        // 使用Mapper的自定义方法
        return baseMapper.selectByUserIdWithLimit(userId, limit);
    }

    @Override
    public ChatSession findExistingSession(Long userId, String sessionType) {
        // 使用Mapper的自定义方法
        return baseMapper.selectByUserIdAndType(userId, sessionType);
    }
    
    @Override
    public void updateLastMessageTime(Long sessionId) {
        // 使用Mapper的自定义方法，直接更新数据库
        baseMapper.updateLastMessageTime(sessionId);
    }
    
    @Override
    public void incrementMessageCount(Long sessionId) {
        // 使用Mapper的自定义方法，直接更新数据库
        baseMapper.incrementMessageCount(sessionId);
    }
    
    @Override
    public void deleteSession(Long sessionId) {
        try {
            // 直接使用Mapper删除会话下的所有消息，避免循环依赖
            QueryWrapper<ChatHistory> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("session_id", sessionId);
            chatHistoryMapper.delete(queryWrapper);
            
            // 再删除会话
            removeById(sessionId);
            
            System.out.println("删除会话成功: " + sessionId);
        } catch (Exception e) {
            System.err.println("删除会话失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("删除会话失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取用户会话统计信息
     * @param userId 用户ID
     * @return 统计信息
     */
    public Map<String, Object> getSessionStatistics(Long userId) {
        return baseMapper.selectSessionStatistics(userId);
    }

    /**
     * 根据标题模糊查询会话
     * @param userId 用户ID
     * @param title 标题关键词
     * @return 会话列表
     */
    public List<ChatSession> searchSessionsByTitle(Long userId, String title) {
        return baseMapper.selectByTitleLike(userId, title);
    }

    /**
     * 获取用户最近活跃的会话
     * @param userId 用户ID
     * @param days 最近天数
     * @return 活跃会话列表
     */
    public List<ChatSession> getActiveSessions(Long userId, Integer days) {
        return baseMapper.selectActiveSessionsByUserId(userId, days);
    }

    /**
     * 获取用户会话总数
     * @param userId 用户ID
     * @return 会话总数
     */
    public int getUserSessionCount(Long userId) {
        return baseMapper.countByUserId(userId);
    }

    /**
     * 根据会话类型统计用户会话数量
     * @param userId 用户ID
     * @param sessionType 会话类型
     * @return 会话数量
     */
    public int getUserSessionCountByType(Long userId, String sessionType) {
        return baseMapper.countByUserIdAndType(userId, sessionType);
    }

    @Override
    public boolean saveBatch(Collection<ChatSession> entityList, int batchSize) {
        return false;
    }

    @Override
    public boolean saveOrUpdateBatch(Collection<ChatSession> entityList, int batchSize) {
        return false;
    }

    @Override
    public boolean updateBatchById(Collection<ChatSession> entityList, int batchSize) {
        return false;
    }

    @Override
    public boolean saveOrUpdate(ChatSession entity) {
        return false;
    }

    @Override
    public ChatSession getOne(Wrapper<ChatSession> queryWrapper, boolean throwEx) {
        return null;
    }

    @Override
    public Optional<ChatSession> getOneOpt(Wrapper<ChatSession> queryWrapper, boolean throwEx) {
        return Optional.empty();
    }

    @Override
    public Map<String, Object> getMap(Wrapper<ChatSession> queryWrapper) {
        return Map.of();
    }

    @Override
    public <V> V getObj(Wrapper<ChatSession> queryWrapper, Function<? super Object, V> mapper) {
        return null;
    }


    @Override
    public Class<ChatSession> getEntityClass() {
        return null;
    }
}

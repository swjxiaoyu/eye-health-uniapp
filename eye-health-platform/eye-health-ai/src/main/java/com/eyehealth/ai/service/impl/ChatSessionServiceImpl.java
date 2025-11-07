package com.eyehealth.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eyehealth.ai.entity.ChatHistory;
import com.eyehealth.ai.entity.ChatSession;
import com.eyehealth.ai.mapper.ChatHistoryMapper;
import com.eyehealth.ai.mapper.ChatSessionMapper;
import com.eyehealth.ai.service.ChatHistoryService;
import com.eyehealth.ai.service.ChatSessionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;

/**
 * AI聊天会话服务实现类
 */
@Service
@Slf4j
public class ChatSessionServiceImpl extends ServiceImpl<ChatSessionMapper, ChatSession> implements ChatSessionService {
    
    @Autowired
    @Lazy
    private ChatHistoryService chatHistoryService;
    
    @Autowired
    private ChatHistoryMapper chatHistoryMapper;
    
    @Override
    public ChatSession createSession(Long userId, String title, String sessionType) {
        // 验证用户是否存在
        if (userId == null) {
            log.error("创建会话失败：用户ID为空");
            throw new IllegalArgumentException("用户ID不能为空");
        }
        
        Long existingUserId = baseMapper.checkUserExists(userId);
        if (existingUserId == null) {
            log.error("创建会话失败：用户不存在，用户ID: {}", userId);
            throw new IllegalArgumentException("用户不存在，用户ID: " + userId + "。请确保用户已注册且未被删除。");
        }
        
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setTitle(title);
        session.setSessionType(sessionType);
        session.setLastMessageTime(new Date());
        session.setMessageCount(0);
        
        try {
            boolean result = save(session);
            if (result) {
                log.info("创建会话成功: userId={}, sessionId={}, title={}, type={}", 
                        userId, session.getId(), title, sessionType);
                return session;
            } else {
                log.error("创建会话失败：保存返回false，用户ID: {}", userId);
                throw new RuntimeException("创建会话失败，请稍后重试");
            }
        } catch (DataIntegrityViolationException e) {
            // 捕获外键约束异常，提供更友好的错误信息
            String errorMessage = e.getMessage();
            if (errorMessage != null && errorMessage.contains("foreign key constraint")) {
                log.error("创建会话失败：外键约束错误，用户ID: {}", userId, e);
                throw new IllegalArgumentException("用户不存在或已被删除，用户ID: " + userId + "。请先注册用户。", e);
            }
            throw e;
        } catch (Exception e) {
            log.error("创建会话失败：未知错误，用户ID: {}", userId, e);
            throw new RuntimeException("创建会话失败: " + e.getMessage(), e);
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

package com.eyehealth.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eyehealth.ai.entity.ChatSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * AI聊天会话Mapper接口
 */
@Mapper
public interface ChatSessionMapper extends BaseMapper<ChatSession> {

    /**
     * 校验用户是否存在（跨库表：user_info）
     * 返回用户ID或null
     */
    @Select("SELECT id FROM user_info WHERE id = #{userId} AND deleted = 0 LIMIT 1")
    Long checkUserExists(@Param("userId") Long userId);

    /**
     * 根据用户ID获取会话列表（按最后消息时间倒序）
     * @param userId 用户ID
     * @param limit 限制数量
     * @return 会话列表
     */
    @Select("SELECT * FROM chat_session WHERE user_id = #{userId} AND deleted = 0 ORDER BY last_message_time DESC LIMIT #{limit}")
    List<ChatSession> selectByUserIdWithLimit(@Param("userId") Long userId, @Param("limit") Integer limit);

    /**
     * 根据用户ID和会话类型查找现有会话
     * @param userId 用户ID
     * @param sessionType 会话类型
     * @return 会话信息
     */
    @Select("SELECT * FROM chat_session WHERE user_id = #{userId} AND session_type = #{sessionType} AND deleted = 0 ORDER BY created_time DESC LIMIT 1")
    ChatSession selectByUserIdAndType(@Param("userId") Long userId, @Param("sessionType") String sessionType);

    /**
     * 更新会话的最后消息时间
     * @param sessionId 会话ID
     * @return 影响行数
     */
    @Update("UPDATE chat_session SET last_message_time = NOW() WHERE id = #{sessionId}")
    int updateLastMessageTime(@Param("sessionId") Long sessionId);

    /**
     * 增加会话的消息数量
     * @param sessionId 会话ID
     * @return 影响行数
     */
    @Update("UPDATE chat_session SET message_count = message_count + 1 WHERE id = #{sessionId}")
    int incrementMessageCount(@Param("sessionId") Long sessionId);

    /**
     * 根据用户ID获取会话总数
     * @param userId 用户ID
     * @return 会话总数
     */
    @Select("SELECT COUNT(*) FROM chat_session WHERE user_id = #{userId} AND deleted = 0")
    int countByUserId(@Param("userId") Long userId);

    /**
     * 根据会话类型统计用户会话数量
     * @param userId 用户ID
     * @param sessionType 会话类型
     * @return 会话数量
     */
    @Select("SELECT COUNT(*) FROM chat_session WHERE user_id = #{userId} AND session_type = #{sessionType} AND deleted = 0")
    int countByUserIdAndType(@Param("userId") Long userId, @Param("sessionType") String sessionType);

    /**
     * 获取用户最近活跃的会话
     * @param userId 用户ID
     * @param days 最近天数
     * @return 活跃会话列表
     */
    @Select("SELECT * FROM chat_session WHERE user_id = #{userId} AND last_message_time >= DATE_SUB(NOW(), INTERVAL #{days} DAY) AND deleted = 0 ORDER BY last_message_time DESC")
    List<ChatSession> selectActiveSessionsByUserId(@Param("userId") Long userId, @Param("days") Integer days);

    /**
     * 根据会话标题模糊查询
     * @param userId 用户ID
     * @param title 标题关键词
     * @return 会话列表
     */
    @Select("SELECT * FROM chat_session WHERE user_id = #{userId} AND title LIKE CONCAT('%', #{title}, '%') AND deleted = 0 ORDER BY last_message_time DESC")
    List<ChatSession> selectByTitleLike(@Param("userId") Long userId, @Param("title") String title);

    /**
     * 获取用户会话统计信息
     * @param userId 用户ID
     * @return 统计信息Map
     */
    @Select("SELECT " +
            "COUNT(*) as totalSessions, " +
            "COUNT(CASE WHEN session_type = 'chat' THEN 1 END) as chatSessions, " +
            "COUNT(CASE WHEN session_type = 'advice' THEN 1 END) as adviceSessions, " +
            "COUNT(CASE WHEN session_type = 'vision' THEN 1 END) as visionSessions, " +
            "COUNT(CASE WHEN session_type = 'analysis' THEN 1 END) as analysisSessions, " +
            "SUM(message_count) as totalMessages " +
            "FROM chat_session WHERE user_id = #{userId} AND deleted = 0")
    java.util.Map<String, Object> selectSessionStatistics(@Param("userId") Long userId);
}

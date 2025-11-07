package com.eyehealth.ai.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eyehealth.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * AI聊天会话实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("chat_session")
public class ChatSession extends BaseEntity {
    
    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;
    
    /**
     * 会话标题
     */
    @TableField("title")
    private String title;
    
    /**
     * 会话类型：chat/advice/vision/analysis
     */
    @TableField("session_type")
    private String sessionType;
    
    /**
     * 最后消息时间
     */
    @TableField("last_message_time")
    private java.util.Date lastMessageTime;
    
    /**
     * 消息数量
     */
    @TableField("message_count")
    private Integer messageCount;
    
    // 会话类型常量
    public static final String SESSION_TYPE_CHAT = "chat";
    public static final String SESSION_TYPE_ADVICE = "advice";
    public static final String SESSION_TYPE_VISION = "vision";
    public static final String SESSION_TYPE_ANALYSIS = "analysis";
    public static final String SESSION_TYPE_SCAN = "scan";
}

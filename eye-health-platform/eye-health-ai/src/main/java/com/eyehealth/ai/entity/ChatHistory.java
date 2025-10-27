package com.eyehealth.ai.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eyehealth.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * AI聊天记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("chat_history")
public class ChatHistory extends BaseEntity {
    
    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;
    
    /**
     * 消息类型：user/ai
     */
    @TableField("message_type")
    private String messageType;
    
    /**
     * 消息内容
     */
    @TableField("content")
    private String content;
    
    /**
     * 会话ID，用于标识同一次对话
     */
    @TableField("session_id")
    private Long sessionId;
    
    // 消息类型常量
    public static final String MESSAGE_TYPE_USER = "user";
    public static final String MESSAGE_TYPE_AI = "ai";
}


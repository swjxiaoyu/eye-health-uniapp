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
     * 会话ID
     */
    @TableField("session_id")
    private Long sessionId;

    /**
     * 消息类型：user/assistant/system
     */
    @TableField("message_type")
    private String messageType;

    /**
     * 消息内容
     */
    @TableField("content")
    private String content;

    // 消息类型常量
    public static final String MESSAGE_TYPE_USER = "user";
    public static final String MESSAGE_TYPE_ASSISTANT = "assistant";
    public static final String MESSAGE_TYPE_AI = "ai";
    public static final String MESSAGE_TYPE_SYSTEM = "system";
}



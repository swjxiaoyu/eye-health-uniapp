package com.eyehealth.ai.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 眼健康聊天VO
 */
@Data
public class EyeHealthChatVO {
    
    /**
     * 会话ID
     */
    private Long sessionId;
    
    /**
     * 会话标题
     */
    private String title;
    
    /**
     * 会话类型
     */
    private String sessionType;
    
    /**
     * 最后消息时间
     */
    private LocalDateTime lastMessageTime;
    
    /**
     * 消息数量
     */
    private Integer messageCount;
    
    /**
     * 未读消息数量
     */
    private Integer unreadCount;
    
    /**
     * 是否置顶
     */
    private Boolean isPinned;
    
    /**
     * 最后一条消息内容
     */
    private String lastMessage;
    
    /**
     * 最后一条消息类型
     */
    private String lastMessageType;
}

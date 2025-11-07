package com.eyehealth.ai.service;

import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

/**
 * 眼健康智能体服务接口
 * 具备Function Calling和上下文记忆能力，专注于眼健康咨询、分析和推荐
 */
public interface SmartAgentService {
	
	/**
	 * 智能聊天流式输出
	 * @param message 用户消息
	 * @param userId 用户ID
	 * @param sessionId 会话ID
	 * @return 流式响应
	 */
	Flux<ServerSentEvent<String>> smartChatStream(String message, Long userId, Long sessionId);

	/**
	 * 智能聊天流式输出（多模态：附带文件URL，如图片等）
	 */
	Flux<ServerSentEvent<String>> smartChatStream(String message, Long userId, Long sessionId, List<String> fileUrls);
	
	/**
	 * 保存到会话上下文
	 * @param sessionId 会话ID
	 * @param userMessage 用户消息
	 * @param aiResponse AI回复
	 * @param toolResult 工具结果
	 * @param intent 意图
	 */
	void saveToSessionContext(Long sessionId, String userMessage, String aiResponse, String toolResult, String intent);

	/**
	 * 获取会话上下文
	 * @param sessionId 会话ID
	 * @return 上下文列表
	 */
	List<Map<String, Object>> getSessionContext(Long sessionId);
	
	/**
	 * 生成标题
	 * @param prompt 提示词
	 * @return 生成的标题
	 */
	String generateTitle(String prompt);
	
	/**
	 * 分析用户意图
	 * @param message 用户消息
	 * @return 意图类型
	 */
	String analyzeUserIntent(String message);
	
	/**
	 * 判断是否应该使用工具
	 * @param intent 意图
	 * @return 是否使用工具
	 */
	boolean shouldUseTool(String intent);
	
	/**
	 * 执行工具
	 * @param intent 意图
	 * @param userId 用户ID
	 * @return 工具执行结果
	 */
	String executeTool(String intent, Long userId);

	/**
	 * 构建系统提示词
	 * @return 系统提示词
	 */
	String buildSystemPrompt();
	
	/**
	 * 构建对话历史
	 * @param context 上下文
	 * @return 对话历史字符串
	 */
	String buildConversationHistory(List<Map<String, Object>> context);

	/**
	 * 构建完整消息
	 * @param message 原始消息
	 * @param toolResult 工具结果
	 * @param intent 意图
	 * @return 完整消息
	 */
	String buildFullMessage(String message, String toolResult, String intent);

	/**
	 * 多模态非流式对话：文本 + 文件（图片等）
	 */
	String multimodalChat(com.eyehealth.ai.dto.MultimodalChatRequest request);
	
	/**
	 * 分析眼睛图片
	 * @param imageUrl 图片URL
	 * @param prompt 分析提示词
	 * @return 分析结果
	 */
	String analyzeEyeImage(String imageUrl, String prompt);
}
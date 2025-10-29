package com.eyehealth.ai.controller;

import com.eyehealth.ai.entity.AiRecommendation;
import com.eyehealth.ai.entity.ChatHistory;
import com.eyehealth.ai.entity.ChatSession;
import com.eyehealth.ai.entity.EyeHealthAnalysis;
import com.eyehealth.ai.service.*;
import com.eyehealth.common.vo.ResultVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;

/**
 * AI功能控制器
 * 提供眼健康AI分析相关接口
 */
@RestController
@RequestMapping("/ai")
@Slf4j
public class AiController {

    @Autowired
    private ChatHistoryService chatHistoryService;

    @Autowired
    private ChatSessionService chatSessionService;

    @Autowired
    private SmartAgentService smartAgentService;

    @Autowired
    private AiRecommendationService aiRecommendationService;

    @Autowired
    private EyeHealthAnalysisService eyeHealthAnalysisService;


    // RAG相关字段已注释
    // @Autowired
    // private VectorStore vectorstore;

    // @Autowired
    // private RedisVectorStore redisVectorStore;

    /**
     * 生成聊天标题
     */
    private String generateChatTitle(String userMessage) {
        try {
            // 构建标题生成提示词
            String prompt = "请根据以下用户问题生成一个简洁的聊天标题（不超过20个字符）：\n" + userMessage;

            // 调用AI生成标题
            String title = smartAgentService.generateTitle(prompt);

            // 清理标题，移除引号等符号
            if (title != null) {
                title = title.replaceAll("[\"']", "").trim();
                if (title.length() > 20) {
                    title = title.substring(0, 20) + "...";
                }
            }

            return title;
        } catch (Exception e) {
            System.err.println("生成标题失败: " + e.getMessage());
            return null;
        }
    }

    /**
     * AI聊天接口 - 流式输出（SSE）
     */
    /**
     * AI聊天接口 - 流式输出（SSE）- GET方式（用于EventSource）
     * 注意：EventSource只支持GET请求
     */
    @GetMapping(value = "/chat-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> chatStream(
            @RequestParam Long userId,
            @RequestParam String message,
            @RequestParam(required = false) Long sessionId) {

        try {
            log.info("用户ID: {}, 用户问题: {}", userId, message);
            log.info("原始消息长度: {}, 消息内容: '{}'", message.length(), message);

            if (userId == null || message == null || message.trim().isEmpty()) {
                return Flux.just(
                        ServerSentEvent.<String>builder("userId 和 message 不能为空")
                                .event("error")
                                .build()
                );
            }

            final String trimmedMessage = message.trim();

            // ===== 使用 defer 延迟执行，避免阻塞 Reactor 主线程 =====
            return Flux.defer(() -> {
                // ===== 聊天上下文、会话处理 =====
                ChatSession finalSession = (sessionId != null) ?
                        chatSessionService.getById(sessionId) :
                        chatSessionService.findExistingSession(userId, ChatSession.SESSION_TYPE_CHAT);

                ChatSession sessionToUse = finalSession;
                if (sessionToUse == null) {
                    String chatTitle = generateChatTitle(trimmedMessage);
                    if (chatTitle == null || chatTitle.trim().isEmpty()) {
                        chatTitle = "新聊天";
                    }
                    sessionToUse = chatSessionService.createSession(userId, chatTitle, ChatSession.SESSION_TYPE_CHAT);
                }

                chatHistoryService.saveUserMessage(userId, trimmedMessage, sessionToUse.getId());
                chatSessionService.updateLastMessageTime(sessionToUse.getId());
                chatSessionService.incrementMessageCount(sessionToUse.getId());

                AtomicReference<StringBuilder> fullResponseRef = new AtomicReference<>(new StringBuilder());
                final ChatSession sessionFinal = sessionToUse;

                // ===== 调用 AI 流式服务（已返回 ServerSentEvent）=====
                return smartAgentService.smartChatStream(trimmedMessage, userId, sessionToUse.getId())
                        .doOnNext(sse -> {
                            // 每收到一个事件块，追加内容用于后续保存
                            try {
                                String content = sse.data(); // 提取文本内容
                                
                                // null 检查
                                if (content != null && !content.isEmpty()) {
                                    log.debug("SSE 数据块: event={}, data={}", sse.event(), content);
                                    if ("message".equals(sse.event())) { // 只记录正常消息
                                        fullResponseRef.get().append(content);
                                    }
                                }
                            } catch (Exception e) {
                                log.warn("处理 SSE 数据块时出错", e);
                            }
                        })
                        .doOnComplete(() -> {
                            try {
                                String fullResponse = fullResponseRef.get().toString().trim();
                                if (!fullResponse.isEmpty()) {
                                    CompletableFuture.runAsync(() -> {
                                        try {
                                            chatHistoryService.saveAiMessage(userId, fullResponse, sessionFinal.getId());
                                            smartAgentService.saveToSessionContext(
                                                    sessionFinal.getId(),
                                                    trimmedMessage,
                                                    fullResponse,
                                                    null,
                                                    null
                                            );
                                        } catch (Exception e) {
                                            log.error("保存聊天历史失败", e);
                                        }
                                    });
                                }
                            } catch (Exception e) {
                                log.error("处理完整响应时出错", e);
                            }
                        })
                        .doOnError(error -> {
                            log.error("AI 流式响应错误", error);
                            CompletableFuture.runAsync(() -> {
                                try {
                                    chatHistoryService.saveAiMessage(userId, "❌ AI 生成异常：" + error.getMessage(), sessionFinal.getId());
                                } catch (Exception e) {
                                    log.error("保存错误消息失败", e);
                                }
                            });
                        });

            }).subscribeOn(Schedulers.boundedElastic());

        } catch (Exception e) {
            log.error("流式聊天异常", e);
            return Flux.just(
                    ServerSentEvent.<String>builder("服务器内部错误：" + e.getMessage())
                            .event("error")
                            .build()
            );
        }
    }

    /**
     * 眼健康数据分析接口
     */
    @PostMapping("/eye-health-analysis")
    public Map<String, Object> analyzeEyeHealth(
            @RequestParam(required = false) Long userId, 
            @RequestParam(required = false, defaultValue = "general") String analysisType) {
        try {
            log.info("开始眼健康数据分析，用户ID: {}, 分析类型: {}", userId, analysisType);
            
            if (userId == null) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "用户ID不能为空");
                result.put("data", null);
                return result;
            }
            
            // 调用眼健康分析服务
            EyeHealthAnalysis analysis = eyeHealthAnalysisService.analyzeUserEyeHealth(userId, analysisType);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "眼健康数据分析完成");
            result.put("data", analysis);
            
            return result;
        } catch (Exception e) {
            log.error("眼健康数据分析失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "分析失败：" + e.getMessage());
            result.put("error", e.getClass().getSimpleName());
            return result;
        }
    }
    
    /**
     * 个性化护眼产品推荐接口
     */
    @GetMapping("/recommend-products")
    public Map<String, Object> recommendProducts(@RequestParam Long userId) {
        try {
            log.info("获取个性化产品推荐，用户ID: {}", userId);
            
            if (userId == null) {
                throw new IllegalArgumentException("用户ID不能为空");
            }
            
            // 生成产品推荐
            List<AiRecommendation> recommendations = aiRecommendationService.generateProductRecommendations(userId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "推荐生成成功");
            result.put("recommendations", recommendations);
            result.put("count", recommendations != null ? recommendations.size() : 0);
            
            return result;
        } catch (IllegalArgumentException e) {
            log.error("产品推荐参数错误", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            result.put("recommendations", new ArrayList<>());
            return result;
        } catch (Exception e) {
            log.error("产品推荐失败，用户ID: " + userId, e);
            e.printStackTrace();
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "推荐失败：" + e.getClass().getSimpleName() + ": " + e.getMessage());
            result.put("recommendations", new ArrayList<>());
            result.put("errorDetail", e.getClass().getName());
            return result;
        }
    }
    
    /**
     * 获取用户推荐历史接口
     */
    @GetMapping("/recommendation-history")
    public Map<String, Object> getRecommendationHistory(@RequestParam Long userId, 
                                                        @RequestParam(required = false) String type) {
        try {
            log.info("获取用户推荐历史，用户ID: {}, 类型: {}", userId, type);
            
            List<AiRecommendation> recommendations = aiRecommendationService.getUserRecommendations(userId, type);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "获取推荐历史成功");
            result.put("recommendations", recommendations);
            result.put("count", recommendations.size());
            
            return result;
        } catch (Exception e) {
            log.error("获取推荐历史失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "获取失败：" + e.getMessage());
            result.put("recommendations", new ArrayList<>());
            return result;
        }
    }
    
    /**
     * 智能推荐接口（基于症状和疲劳等级）
     */
    @PostMapping("/smart-recommend")
    public Map<String, Object> smartRecommend(@RequestParam Long userId,
                                             @RequestParam(required = false) String symptoms,
                                             @RequestParam(required = false) Integer fatigueLevel) {
        try {
            log.info("智能推荐，用户ID: {}, 症状: {}, 疲劳等级: {}", userId, symptoms, fatigueLevel);
            
            List<AiRecommendation> recommendations = aiRecommendationService.smartRecommendations(userId, symptoms, fatigueLevel);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "智能推荐生成成功");
            result.put("recommendations", recommendations);
            result.put("count", recommendations.size());
            
            return result;
        } catch (Exception e) {
            log.error("智能推荐失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "推荐失败：" + e.getMessage());
            result.put("recommendations", new ArrayList<>());
            return result;
        }
    }
    
    /**
     * 标记推荐为已查看
     */
    @PostMapping("/mark-viewed")
    public Map<String, Object> markAsViewed(@RequestParam Long recommendationId) {
        try {
            log.info("标记推荐为已查看，推荐ID: {}", recommendationId);
            
            aiRecommendationService.markAsViewed(recommendationId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "标记成功");
            
            return result;
        } catch (Exception e) {
            log.error("标记推荐失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "标记失败：" + e.getMessage());
            return result;
        }
    }
    
    /**
     * 标记推荐为已采纳
     */
    @PostMapping("/mark-adopted")
    public Map<String, Object> markAsAdopted(@RequestParam Long recommendationId) {
        try {
            log.info("标记推荐为已采纳，推荐ID: {}", recommendationId);
            
            aiRecommendationService.markAsAdopted(recommendationId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "标记成功");
            
            return result;
        } catch (Exception e) {
            log.error("标记推荐失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "标记失败：" + e.getMessage());
            return result;
        }
    }
    
    /**
     * 眼健康建议生成接口
     */
    @PostMapping("/eye-health-advice")
    public Map<String, Object> generateEyeHealthAdvice(@RequestParam Long userId, @RequestParam(required = false) String symptoms) {
        try {
            // TODO: 实现眼健康建议生成
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "眼健康建议生成功能待实现");
            result.put("advice", "请保持良好的用眼习惯，定期进行视力检查");
            return result;
        } catch (Exception e) {
            log.error("眼健康建议生成失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "建议生成失败：" + e.getMessage());
            return result;
        }
    }
    
    /**
     * 多模态对话接口 - 支持图片输入
     */
    @PostMapping("/multimodal-chat")
    public Map<String, Object> multimodalChat(
            @RequestParam Long userId,
            @RequestParam String message,
            @RequestParam(required = false) String imageBase64,
            @RequestParam(required = false) String audioBase64) {
        try {
            // TODO: 实现多模态对话
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "多模态对话功能待实现");
            result.put("hasImage", imageBase64 != null && !imageBase64.isEmpty());
            result.put("hasAudio", audioBase64 != null && !audioBase64.isEmpty());
            return result;
        } catch (Exception e) {
            log.error("多模态对话失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "对话失败：" + e.getMessage());
            return result;
        }
    }
    
    /**
     * 获取用户聊天记录接口
     */
    @GetMapping("/chat-history")
    public ResultVO<List<ChatHistory>> getChatHistory(
            @RequestParam Long userId,
            @RequestParam(required = false) Long sessionId,
            @RequestParam(defaultValue = "50") int limit) {
        try {
            List<ChatHistory> chatHistory;
            
            if (sessionId != null) {
                // 获取特定会话的聊天记录
                chatHistory = chatHistoryService.getSessionChatHistory(sessionId);
            } else {
                // 获取用户最近的聊天记录
                chatHistory = chatHistoryService.getUserChatHistory(userId, limit);
            }
            
            return ResultVO.success(chatHistory);
        } catch (Exception e) {
            log.error("获取聊天记录失败", e);
            return ResultVO.error("获取聊天记录失败：" + e.getMessage());
        }
    }
    
    /**
     * 清空用户聊天记录接口
     */
    @DeleteMapping("/chat-history")
    public ResultVO<Void> clearChatHistory(@RequestParam Long userId) {
        try {
            chatHistoryService.clearUserChatHistory(userId);
            return ResultVO.success("聊天记录已清空");
        } catch (Exception e) {
            log.error("清空聊天记录失败", e);
            return ResultVO.error("清空聊天记录失败：" + e.getMessage());
        }
    }
    
    /**
     * 眼健康数据记录接口
     */
    @PostMapping("/record-eye-health")
    public Map<String, Object> recordEyeHealth(
            @RequestParam Long userId,
            @RequestParam String recordType,
            @RequestParam(required = false) String leftEyeVision,
            @RequestParam(required = false) String rightEyeVision,
            @RequestParam(required = false) Integer fatigueLevel,
            @RequestParam(required = false) Integer usageDuration,
            @RequestParam(required = false) String symptoms) {
        try {
            // TODO: 实现眼健康数据记录
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "眼健康数据记录功能待实现");
            result.put("recordType", recordType);
            return result;
        } catch (Exception e) {
            log.error("眼健康数据记录失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "记录失败：" + e.getMessage());
            return result;
        }
    }
}

package com.eyehealth.ai.controller;

import com.eyehealth.ai.entity.AiRecommendation;
import com.eyehealth.ai.entity.ChatHistory;
import com.eyehealth.ai.entity.ChatSession;
import com.eyehealth.ai.entity.EyeHealthAnalysis;
import com.eyehealth.ai.service.*;
import org.springframework.web.multipart.MultipartFile;
import com.eyehealth.ai.storage.FileIndex;
import com.eyehealth.common.vo.ResultVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

    @Autowired
    private FileIndex fileIndex;

    @Autowired
    private VoiceRecognitionService voiceRecognitionService;


    // RAG相关字段已注释
    // @Autowired
    // private VectorStore vectorstore;

    // @Autowired
    // private RedisVectorStore redisVectorStore;

	/**
	 * 获取用户会话列表（按最后消息时间倒序）
	 */
	@GetMapping("/chat-sessions")
	public ResultVO<List<ChatSession>> getUserChatSessions(
			@RequestParam Long userId,
			@RequestParam(defaultValue = "50") Integer limit) {
		try {
			if (userId == null) {
				return ResultVO.error("userId 不能为空");
			}
			if (limit == null || limit <= 0) {
				limit = 50;
			}
			List<ChatSession> sessions = chatSessionService.getUserSessions(userId, limit);
			return ResultVO.success(sessions);
		} catch (Exception e) {
			log.error("获取会话列表失败", e);
			return ResultVO.error("获取会话列表失败：" + e.getMessage());
		}
	}

	/**
	 * 创建会话（若需要自定义标题/类型）
	 */
	@PostMapping("/chat-session/create")
	public ResultVO<ChatSession> createChatSession(
			@RequestParam Long userId,
			@RequestParam(required = false) String title,
			@RequestParam(required = false, defaultValue = ChatSession.SESSION_TYPE_CHAT) String sessionType) {
		try {
			String finalTitle = (title == null || title.trim().isEmpty()) ? "新聊天" : title.trim();
			ChatSession session = chatSessionService.createSession(userId, finalTitle, sessionType);
			return ResultVO.success(session);
		} catch (Exception e) {
			log.error("创建会话失败", e);
			return ResultVO.error("创建会话失败：" + e.getMessage());
		}
	}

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
     * 创建新的聊天会话
     */
    @PostMapping(value = "/chat-session/create", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> createChatSession(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String title,
            @RequestBody(required = false) Map<String, Object> body) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 兼容：优先取 query/form 参数，其次取 JSON body
            if (userId == null && body != null) {
                Object uid = body.get("userId");
                if (uid instanceof Number) userId = ((Number) uid).longValue();
                else if (uid instanceof String) {
                    try {
                        userId = Long.parseLong(((String) uid).trim());
                    } catch (Exception ignored) {
                    }
                }
            }
            if ((title == null || title.trim().isEmpty()) && body != null) {
                Object t = body.get("title");
                if (t instanceof String) title = ((String) t).trim();
            }

            if (userId == null) {
                result.put("success", false);
                result.put("message", "userId 不能为空");
                return result;
            }

            String finalTitle = (title != null && !title.trim().isEmpty()) ? title.trim() : "新聊天";
            ChatSession session = chatSessionService.createSession(userId, finalTitle, ChatSession.SESSION_TYPE_CHAT);
            result.put("success", true);
            result.put("message", "创建成功");
            Map<String, Object> data = new HashMap<>();
            data.put("sessionId", session.getId());
            data.put("title", session.getTitle());
            result.put("data", data);
            return result;
        } catch (Exception e) {
            log.error("创建聊天会话失败", e);
            result.put("success", false);
            result.put("message", "创建失败：" + e.getMessage());
            return result;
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
            @RequestParam(required = false) Long sessionId,
            @RequestParam(required = false) String token,
            @RequestParam(required = false) String fileIds) {

        try {
            log.info("用户ID: {}, 用户问题: {}, Token: {}", userId, message, token != null ? "已提供" : "未提供");
            log.info("原始消息长度: {}, 消息内容: '{}'", message != null ? message.length() : 0, message);
            log.info("附带文件: {}", fileIds);

            // 检查必需的服务是否已注入
            if (chatSessionService == null) {
                log.error("chatSessionService 未注入");
                return Flux.just(
                        ServerSentEvent.<String>builder("服务器配置错误：聊天会话服务未初始化")
                                .event("error")
                                .build()
                );
            }
            if (chatHistoryService == null) {
                log.error("chatHistoryService 未注入");
                return Flux.just(
                        ServerSentEvent.<String>builder("服务器配置错误：聊天历史服务未初始化")
                                .event("error")
                                .build()
                );
            }
            if (smartAgentService == null) {
                log.error("smartAgentService 未注入");
                return Flux.just(
                        ServerSentEvent.<String>builder("服务器配置错误：智能体服务未初始化")
                                .event("error")
                                .build()
                );
            }

            if (userId == null || message == null || message.trim().isEmpty()) {
                return Flux.just(
                        ServerSentEvent.<String>builder("userId 和 message 不能为空")
                                .event("error")
                                .build()
                );
            }

            final String trimmedMessage = message.trim();

            // 解析 fileIds -> urls
            final List<String> fileUrls = parseFileIdsToUrls(fileIds);

            // ===== 使用 defer 延迟执行，避免阻塞 Reactor 主线程 =====
            return Flux.defer(() -> {
                try {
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
                        log.info("创建新会话: {}", sessionToUse.getId());
                    } else {
                        boolean isDefaultTitle = "新聊天".equals(sessionToUse.getTitle());
                        boolean isFirstMessage = sessionToUse.getMessageCount() == 0;
                        if (isFirstMessage && isDefaultTitle) {
                            String newTitle = generateChatTitle(trimmedMessage);
                            if (newTitle != null && !newTitle.trim().isEmpty() && !"新聊天".equals(newTitle.trim())) {
                                // 更新标题
                                sessionToUse.setTitle(newTitle.trim());
                                chatSessionService.updateById(sessionToUse);
                                log.info("已更新会话 {} 标题为: {}", sessionToUse.getId(), newTitle);
                            }
                        }
                    }

                    chatHistoryService.saveUserMessage(userId, trimmedMessage, sessionToUse.getId());
                    chatSessionService.updateLastMessageTime(sessionToUse.getId());
                    chatSessionService.incrementMessageCount(sessionToUse.getId());

                    AtomicReference<StringBuilder> fullResponseRef = new AtomicReference<>(new StringBuilder());
                    final ChatSession sessionFinal = sessionToUse;

                    // ===== 调用 AI 流式服务（已返回 ServerSentEvent）=====
                    return smartAgentService.smartChatStream(trimmedMessage, userId, sessionToUse.getId(), fileUrls)
                            .doOnNext(sse -> {
                                // 每收到一个事件块，追加内容用于后续保存
                                String content = sse.data(); // 提取文本内容
                                log.debug("SSE 数据块: event={}, data={}", sse.event(), content);
                                if ("message".equals(sse.event())) { // 只记录正常消息
                                    fullResponseRef.get().append(content);
                                }
                            })
                            .doOnComplete(() -> {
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
                                            log.error("保存AI消息失败", e);
                                        }
                                    });
                                }
                            })
                            .doOnError(error -> {
                                log.error("AI流式生成错误", error);
                                CompletableFuture.runAsync(() -> {
                                    try {
                                        chatHistoryService.saveAiMessage(userId, "❌ AI 生成异常：" + error.getMessage(), sessionFinal.getId());
                                    } catch (Exception e) {
                                        log.error("保存错误消息失败", e);
                                    }
                                });
                            })
                            .onErrorResume(throwable -> {
                                log.error("AI流式生成异常，返回错误事件", throwable);
                                return Flux.just(ServerSentEvent.<String>builder("❌ AI生成异常：" + throwable.getMessage())
                                        .event("error")
                                        .build());
                            });

                } catch (Exception e) {
                    log.error("处理聊天请求时发生异常", e);
                    return Flux.just(ServerSentEvent.<String>builder("处理请求失败：" + e.getMessage())
                            .event("error")
                            .build());
                }
            }).subscribeOn(Schedulers.boundedElastic())
                    .onErrorResume(throwable -> {
                        log.error("Flux defer 异常", throwable);
                        return Flux.just(ServerSentEvent.<String>builder("服务器内部错误：" + throwable.getMessage())
                                .event("error")
                                .build());
                    });

        } catch (Exception e) {
            log.error("流式聊天异常", e);
            return Flux.just(
                    ServerSentEvent.<String>builder("服务器内部错误：" + e.getMessage())
                            .event("error")
                            .build()
            );
        }
    }

    private List<String> parseFileIdsToUrls(String fileIds) {
        if (fileIds == null || fileIds.trim().isEmpty()) return new ArrayList<>();
        List<String> items = Stream.of(fileIds.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
        
        // 判断是URL还是ID：如果以http://或https://开头，直接作为URL使用
        List<String> urls = new ArrayList<>();
        for (String item : items) {
            if (item.startsWith("http://") || item.startsWith("https://")) {
                // 已经是URL，直接使用
                urls.add(item);
                log.debug("检测到URL格式的文件: {}", item);
            } else {
                // 是ID，需要通过fileIndex解析
                List<String> resolved = fileIndex.resolveAll(java.util.Collections.singletonList(item));
                if (resolved != null && !resolved.isEmpty()) {
                    urls.addAll(resolved);
                } else {
                    log.warn("无法解析文件ID: {}, 可能文件索引中不存在", item);
                }
            }
        }
        log.info("解析后的文件URL列表: {}", urls);
        return urls;
    }

    /**
     * 眼健康数据分析接口
     */
    @PostMapping("/eye-health-analysis")
    public Map<String, Object> analyzeEyeHealth(@RequestParam Long userId, @RequestParam String analysisType) {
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
            result.put("count", recommendations.size());

            return result;
        } catch (IllegalArgumentException e) {
            log.error("产品推荐参数错误", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            result.put("recommendations", new ArrayList<>());
            return result;
        } catch (Exception e) {
            log.error("产品推荐失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "推荐失败：" + e.getMessage());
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
    public Map<String, Object> multimodalChat(@RequestBody com.eyehealth.ai.dto.MultimodalChatRequest request) {
        try {
            String reply = smartAgentService.multimodalChat(request);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            Map<String, Object> data = new HashMap<>();
            data.put("reply", reply);
            result.put("data", data);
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

    /**
     * 语音识别接口（上传音频文件并识别，一步到位）
     *
     * @param file     音频文件
     * @param fileName 文件名（可选）
     * @return 识别结果
     */
    @PostMapping(value = "/voice-recognition-upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResultVO<Map<String, String>> voiceRecognitionUpload(
            @RequestPart("file") MultipartFile file,
            @RequestParam(required = false) String fileName) {
        try {
            log.info("收到语音识别请求，文件名: {}, 大小: {} bytes",
                    file.getOriginalFilename(), file.getSize());

            // 验证文件
            if (file == null || file.isEmpty()) {
                return ResultVO.error("请上传音频文件");
            }

            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null ||
                    (!contentType.startsWith("audio/") &&
                            !contentType.equals("application/octet-stream"))) {
                return ResultVO.error("仅支持音频文件上传");
            }

            // 调用语音识别服务
            String text = voiceRecognitionService.recognize(file);

            // 构建返回结果
            Map<String, String> result = new HashMap<>();
            result.put("text", text);
            result.put("transcript", text);

            log.info("语音识别成功，识别结果: {}", text);
            return ResultVO.success(result);

        } catch (Exception e) {
            log.error("语音识别失败", e);
            return ResultVO.error("语音识别失败：" + e.getMessage());
        }
    }

    /**
     * 语音识别接口（通过音频URL识别）
     *
     * @param request 包含audioUrl和duration的请求体
     * @return 识别结果
     */
    @PostMapping(value = "/voice-recognition", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResultVO<Map<String, String>> voiceRecognition(
            @RequestBody Map<String, Object> request) {
        try {
            String audioUrl = (String) request.get("audioUrl");
            Integer duration = (Integer) request.get("duration");

            log.info("收到语音识别请求，音频URL: {}, 时长: {} ms", audioUrl, duration);

            if (audioUrl == null || audioUrl.isEmpty()) {
                return ResultVO.error("音频URL不能为空");
            }

            // 调用语音识别服务
            String text = voiceRecognitionService.recognizeByUrl(audioUrl);

            // 构建返回结果
            Map<String, String> result = new HashMap<>();
            result.put("text", text);
            result.put("transcript", text);

            log.info("语音识别成功，识别结果: {}", text);
            return ResultVO.success(result);

        } catch (Exception e) {
            log.error("语音识别失败", e);
            return ResultVO.error("语音识别失败：" + e.getMessage());
        }
    }

    /**
     * 清理过期的推荐记录接口
     * @param days 保留天数（可选，默认30天）
     * @return 清理结果
     */
    @PostMapping("/clean-expired-recommendations")
    public Map<String, Object> cleanExpiredRecommendations(@RequestParam(required = false) Integer days) {
        try {
            log.info("清理过期推荐记录，保留天数: {}", days != null ? days : 30);
            
            int deletedCount = aiRecommendationService.cleanExpiredRecommendations(days);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "清理完成");
            result.put("deletedCount", deletedCount);
            
            return result;
        } catch (Exception e) {
            log.error("清理过期推荐记录失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "清理失败：" + e.getMessage());
            result.put("deletedCount", 0);
            return result;
        }
    }
}

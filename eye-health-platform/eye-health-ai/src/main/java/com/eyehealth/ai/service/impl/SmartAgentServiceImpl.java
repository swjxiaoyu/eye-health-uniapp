package com.eyehealth.ai.service.impl;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.eyehealth.ai.service.SmartAgentService;
import com.eyehealth.ai.tools.EyeHealthTools;
import com.eyehealth.user.service.UserService;
import com.eyehealth.user.vo.UserVO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeType;
import org.springframework.util.MimeTypeUtils;
import org.springframework.util.StreamUtils;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 眼健康智能体服务实现类
 * 具备Function Calling和上下文记忆能力，专注于眼健康咨询、分析和推荐
 */
@Service
@Slf4j
public class SmartAgentServiceImpl implements SmartAgentService {

    @Autowired
    private ChatClient chatClient;

    @Autowired
    private UserService userService;

    @Autowired
    private EyeHealthTools eyeHealthTools;


    // 上下文记忆存储 - 每个会话的对话上下文（按sessionId存储，确保会话间记忆独立）
    private final Map<Long, List<Map<String, Object>>> sessionContexts = new ConcurrentHashMap<>();

    // 可用的工具函数
    private final Map<String, FunctionTool> availableTools = new HashMap<>();

    public SmartAgentServiceImpl() {
        // 初始化可用工具
        initializeTools();
    }

    @Override
    public Flux<ServerSentEvent<String>> smartChatStream(String message, Long userId, Long sessionId) {
        // 向后兼容：无文件输入时委托到带文件重载，传入 null
        return smartChatStream(message, userId, sessionId, null);
    }

    @Override
    public Flux<ServerSentEvent<String>> smartChatStream(String message, Long userId, Long sessionId, List<String> fileUrls) {
        try {
            // 检查 chatClient 是否已注入
            if (chatClient == null) {
                log.error("chatClient 未注入，无法处理聊天请求");
                return Flux.just(ServerSentEvent.<String>builder("AI服务未正确配置，请联系管理员")
                        .event("error")
                        .build());
            }
            
            // 1. 获取上下文（和 sync 逻辑一致）
            List<Map<String, Object>> context = getSessionContext(sessionId);
            String intent = analyzeUserIntent(message);

            // 检查是否为非眼健康相关问题
            if ("non_eye_health_related".equals(intent)) {
                String professionalResponse = "我是专业的眼健康顾问，主要帮助您保护视力和改善眼健康。关于" + message + "的话题，我建议您咨询相关专业人士。\n\n" +
                        "如果您有任何眼健康相关的问题，比如视力保护、眼疲劳缓解、护眼产品等，我很乐意为您提供专业建议。";
                return Flux.just(ServerSentEvent.<String>builder(professionalResponse)
                        .event("message")
                        .build());
            }

            String toolResult = "";
            if (shouldUseTool(intent)) {
                toolResult = executeTool(intent, userId);
            }

            // 2. 构建 prompt
            String systemPrompt = buildSystemPrompt();
            String conversationHistory = buildConversationHistory(context);
            String fullMessage = buildFullMessage(message, toolResult, intent);
            String prompt = String.format(
                    "%s\n\n对话历史：\n%s\n\n用户消息：%s\n\n请基于以上信息提供专业的眼健康建议。",
                    systemPrompt, conversationHistory, fullMessage
            );

            // 3. 检查输入长度限制
            String finalPrompt = prompt;
            if (finalPrompt.length() > 2000) {
                log.warn("输入长度超过限制，截断处理。原始长度: {}", finalPrompt.length());
                finalPrompt = finalPrompt.substring(0, 2000) + "...";
            }

            // RAG检索增强部分已注释
            // 4. 配置RAG检索增强
            // log.info("开始配置RAG检索增强");
            //
            // // 获取VectorStore（自动选择Redis或内存存储）
            // VectorStore vectorStore = getVectorStore();
            //
            // // 先测试VectorStore是否可用
            // if (vectorStore == null) {
            //     log.error("VectorStore为空，无法使用RAG功能");
            //     return Flux.just("❌ RAG功能不可用：VectorStore未初始化");
            // }
            //
            // // 测试检索功能
            // try {
            //     // 确保检索文本长度在有效范围内 [1, 2048]
            //     String searchQuery = message != null ? message.trim() : "";
            //     if (searchQuery.isEmpty()) {
            //         searchQuery = "睡眠健康"; // 默认查询词
            //     } else if (searchQuery.length() > 2048) {
            //         searchQuery = searchQuery.substring(0, 2048); // 截断过长文本
            //     }
            //
            //     List<Document> testDocs = redisVectorStore.similaritySearch(searchQuery);
            //     log.info("RAG检索测试成功，检索到{}个相关文档", testDocs.size());
            //     for (int i = 0; i < Math.min(3, testDocs.size()); i++) {
            //         log.info("检索文档{}: {}", i+1, testDocs.get(i).getText().substring(0, Math.min(100, testDocs.get(i).getText().length())));
            //     }
            // } catch (Exception e) {
            //     log.error("RAG检索测试失败", e);
            //     return Flux.just("❌ RAG检索失败：" + e.getMessage());
            // }
            //
            // RetrievalAugmentationAdvisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
            //         .documentRetriever(VectorStoreDocumentRetriever.builder()
            //                 .vectorStore(redisVectorStore)
            //                 .build())
            //         .build();
            // log.info("RAG检索增强配置完成");

            // 4. 调用AI流式生成（根据 fileUrls 附加多模态输入）
            List<String> safeFileUrls = fileUrls == null ? Collections.emptyList() : fileUrls;
            return chatClient.prompt()
                    //.tools(new EyeHealthTools())
                    .user(u -> {
                        u.text(message);
                        // 附件：根据扩展名选择 MIME，仅支持常见图片，其他以引用文本形式加入
                        for (String url : safeFileUrls) {
                            if (url == null || url.isEmpty()) continue;
                            MimeType mt = detectMimeTypeFromUrl(url);
                            try {
                                var res = new org.springframework.core.io.UrlResource(url);
                                // 支持所有常见图片格式
                                if (MimeTypeUtils.IMAGE_JPEG.equals(mt) || 
                                    MimeTypeUtils.IMAGE_PNG.equals(mt) || 
                                    new MimeType("image", "webp").equals(mt) ||
                                    new MimeType("image", "gif").equals(mt) ||
                                    new MimeType("image", "bmp").equals(mt)) {
                                    log.debug("添加图片媒体: {}, MIME类型: {}", url, mt);
                                    u.media(mt, res);
                                } else {
                                    log.debug("非图片文件，作为文本附件: {}", url);
                                    u.text("\n附件:" + url);
                                }
                            } catch (Exception ex) {
                                log.warn("加载附件失败: {}, 错误: {}", url, ex.getMessage(), ex);
                                // 如果加载失败，尝试作为文本附件
                                u.text("\n附件(加载失败):" + url);
                            }
                        }
                    })
                    .options(DashScopeChatOptions.builder().withModel("qwen-vl-max").withMultiModel(true).build())
                    .stream()
                    .chatResponse()
                    .flatMap(token -> {
                        // 从 ChatResponse 中取出文本
                        String content = "[空响应]";
                        try {
                            String json = new ObjectMapper().writeValueAsString(token.getResult());
                            // 简单匹配 content 或 text 字段
                            JsonNode node = new ObjectMapper().readTree(json);
                            if (node.has("output")) {
                                JsonNode output = node.get("output");
                                if (output.has("text")) content = output.get("text").asText();
                                else if (output.has("content")) content = output.get("content").asText();
                            }
                        } catch (Exception e) {
                            log.error("解析 AI 响应失败", e);
                            content = "";
                        }

                        // 如果内容为空，返回空的 Flux
                        if (content.isEmpty()) {
                            return Flux.empty();
                        }

                        // ✅ 使用 ServerSentEvent<String> 包装
                        ServerSentEvent<String> event = ServerSentEvent.<String>builder(content)
                                .event("message")
                                .id(String.valueOf(System.currentTimeMillis()))
                                .retry(Duration.ofSeconds(3))
                                .build();
                        return Flux.just(event);
                    })
                    .doOnNext(sse -> log.debug("AI流式响应: {}", sse.data()))
                    .doOnComplete(() -> log.info("AI流式响应完成"))
                    .doOnError(error -> log.error("AI流式响应错误", error))
                    .onErrorResume(throwable -> {
                        log.error("AI流式生成失败", throwable);
                        return Flux.just(ServerSentEvent.<String>builder("❌ AI生成异常：" + throwable.getMessage())
                                .event("error")
                                .build());
                    });

        } catch (Exception e) {
            log.error("准备流式请求失败", e);
            return Flux.just(ServerSentEvent.<String>builder("❌ 准备失败：" + e.getMessage())
                    .event("error")
                    .build());
        }
    }

    @Override
    public String multimodalChat(com.eyehealth.ai.dto.MultimodalChatRequest request) {
        try {
            var prompt = chatClient
                    .prompt()
                    .user(u -> {
                        u.text(request.getMessage() == null ? "" : request.getMessage());
                        // single imageUrl
                        if (request.getImageUrl() != null && !request.getImageUrl().isEmpty()) {
                            try {
                                var res = new org.springframework.core.io.UrlResource(request.getImageUrl());
                                MimeType mt = detectMimeTypeFromUrl(request.getImageUrl());
                                u.media(mt, res);
                            } catch (Exception ignored) {
                            }
                        }
                        // files list (attach images only for now)
                        if (request.getFiles() != null) {
                            for (var f : request.getFiles()) {
                                if (f.getUrl() == null || f.getUrl().isEmpty()) continue;
                                MimeType mt = detectMimeTypeFromUrl(f.getUrl());
                                if (MimeTypeUtils.IMAGE_JPEG.equals(mt) || MimeTypeUtils.IMAGE_PNG.equals(mt) ||
                                        new MimeType("image", "webp").equals(mt)) {
                                    try {
                                        var res = new org.springframework.core.io.UrlResource(f.getUrl());
                                        u.media(mt, res);
                                    } catch (Exception ignored) {
                                    }
                                } else {
                                    // non-image: add as reference text
                                    u.text("\n附件: " + (f.getName() != null ? f.getName() : f.getUrl()) + " - " + f.getUrl());
                                }
                            }
                        }
                    })
                    .call();

            return prompt.content();
        } catch (Exception e) {
            log.error("多模态对话失败", e);
            return "抱歉，处理多模态输入时发生错误，请稍后重试。";
        }
    }

    @Override
    public String analyzeEyeImage(String imageUrl, String prompt) {
        try {
            log.info("开始分析眼睛图片，图片URL: {}", imageUrl);
            
            return chatClient.prompt()
                    .user(u -> {
                        u.text(prompt);
                        // 添加图片
                        try {
                            var resource = new UrlResource(imageUrl);
                            MimeType mimeType = detectMimeTypeFromUrl(imageUrl);
                            u.media(mimeType, resource);
                        } catch (Exception e) {
                            log.warn("加载图片失败: {}", imageUrl, e);
                        }
                    })
                    .options(DashScopeChatOptions.builder().withModel("qwen-vl-max").withMultiModel(true).build())
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("分析眼睛图片失败", e);
            return "图片分析失败，请稍后重试。";
        }
    }
    
    private MimeType detectMimeTypeFromUrl(String url) {
        if (url == null || url.isEmpty()) {
            return MimeTypeUtils.APPLICATION_OCTET_STREAM;
        }
        // 移除查询参数，只检查路径部分
        String path = url;
        int queryIndex = url.indexOf('?');
        if (queryIndex > 0) {
            path = url.substring(0, queryIndex);
        }
        String lower = path.toLowerCase();
        if (lower.endsWith(".png")) return MimeTypeUtils.IMAGE_PNG;
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return MimeTypeUtils.IMAGE_JPEG;
        if (lower.endsWith(".webp")) return new MimeType("image", "webp");
        if (lower.endsWith(".gif")) return new MimeType("image", "gif");
        if (lower.endsWith(".bmp")) return new MimeType("image", "bmp");
        return MimeTypeUtils.APPLICATION_OCTET_STREAM;
    }

    @Override
    public void saveToSessionContext(Long sessionId, String userMessage, String aiResponse, String toolResult, String intent) {
        List<Map<String, Object>> context = sessionContexts.computeIfAbsent(sessionId, k -> new ArrayList<>());

        // 添加用户消息
        Map<String, Object> userEntry = new HashMap<>();
        userEntry.put("role", "user");
        userEntry.put("content", userMessage);
        userEntry.put("timestamp", LocalDateTime.now());
        context.add(userEntry);

        // 添加AI回复
        Map<String, Object> aiEntry = new HashMap<>();
        aiEntry.put("role", "assistant");
        aiEntry.put("content", aiResponse);
        aiEntry.put("timestamp", LocalDateTime.now());
        if (toolResult != null && !toolResult.isEmpty()) {
            aiEntry.put("toolResult", toolResult);
        }
        if (intent != null && !intent.isEmpty()) {
            aiEntry.put("intent", intent);
        }
        context.add(aiEntry);

        // 限制上下文长度，保留最近10轮对话
        if (context.size() > 20) {
            context.subList(0, context.size() - 20).clear();
        }

        log.debug("保存会话上下文，会话ID: {}, 上下文大小: {}", sessionId, context.size());
    }

    @Override
    public List<Map<String, Object>> getSessionContext(Long sessionId) {
        return sessionContexts.getOrDefault(sessionId, new ArrayList<>());
    }

    @Override
    public String generateTitle(String prompt) {
        try {
            return chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("生成标题失败", e);
            return "新聊天";
        }
    }

    /**
     * 初始化可用工具
     */
    private void initializeTools() {
        // 工具1：获取眼健康数据
        availableTools.put("get_eye_health_data", new FunctionTool(
                "get_eye_health_data",
                "获取用户的眼健康数据",
                "当用户询问眼健康情况、视力检测、眼疲劳记录时使用",
                Arrays.asList("userId"),
                (params, userId) -> {
                    try {
                        Map<String, Object> result = eyeHealthTools.getEyeHealthData(userId);
                        return result.toString();
                    } catch (Exception e) {
                        return "获取眼健康数据失败: " + e.getMessage();
                    }
                }
        ));

        // 工具2：获取用户信息
        availableTools.put("get_user_info", new FunctionTool(
                "get_user_info",
                "获取用户基本信息",
                "当需要了解用户基本信息时使用",
                Arrays.asList(),
                (params, userId) -> {
                    try {
                        UserVO userInfo = userService.getUserInfo(userId);
                        var user = userService.getUserInfo(userId);
                        return buildUserInfoSummary(user);
                    } catch (Exception e) {
                        return "用户信息获取失败";
                    }
                }
        ));

        // 工具3：分析眼健康质量
        availableTools.put("analyze_eye_health", new FunctionTool(
                "analyze_eye_health",
                "分析眼健康质量",
                "当用户询问眼健康分析、视力评估时使用",
                Arrays.asList("userId", "analysisType"),
                (params, userId) -> {
                    try {
                        String analysisType = params.getOrDefault("analysisType", "daily").toString();
                        Map<String, Object> result = eyeHealthTools.analyzeEyeHealth(userId, analysisType);
                        return result.toString();
                    } catch (Exception e) {
                        return "眼健康分析失败: " + e.getMessage();
                    }
                }
        ));

        // 工具4：获取眼健康趋势
        availableTools.put("get_eye_health_trend", new FunctionTool(
                "get_eye_health_trend",
                "获取眼健康趋势分析",
                "当用户询问眼健康趋势、视力变化、用眼习惯变化时使用",
                Arrays.asList("userId", "days"),
                (params, userId) -> {
                    try {
                        String daysStr = params.getOrDefault("days", "30").toString();
                        Integer days = Integer.parseInt(daysStr);
                        Map<String, Object> result = eyeHealthTools.getEyeHealthTrend(userId, days);
                        return result.toString();
                    } catch (Exception e) {
                        return "获取眼健康趋势失败: " + e.getMessage();
                    }
                }
        ));

        // 工具5：推荐护眼产品
        availableTools.put("recommend_products", new FunctionTool(
                "recommend_products",
                "推荐护眼相关产品",
                "当用户询问护眼产品推荐、护眼设备推荐、购买建议时使用",
                Arrays.asList("userId", "reason"),
                (params, userId) -> {
                    try {
                        String reason = params.getOrDefault("reason", "护眼").toString();
                        Map<String, Object> result = eyeHealthTools.recommendProducts(userId, reason);
                        return result.toString();
                    } catch (Exception e) {
                        return "推荐护眼产品失败: " + e.getMessage();
                    }
                }
        ));

        // 工具6：搜索产品
        availableTools.put("search_products", new FunctionTool(
                "search_products",
                "搜索特定产品",
                "当用户询问特定产品、品牌、价格时使用",
                Arrays.asList("keyword", "limit"),
                (params, userId) -> {
                    try {
                        String keyword = params.getOrDefault("keyword", "").toString();
                        String limitStr = params.getOrDefault("limit", "10").toString();
                        Integer limit = Integer.parseInt(limitStr);
                        Map<String, Object> result = eyeHealthTools.searchProducts(keyword, limit);
                        return result.toString();
                    } catch (Exception e) {
                        return "搜索产品失败: " + e.getMessage();
                    }
                }
        ));

        // 工具7：生成眼健康建议
        availableTools.put("generate_eye_health_advice", new FunctionTool(
                "generate_eye_health_advice",
                "生成眼健康建议",
                "当用户询问护眼建议、改善方案时使用",
                Arrays.asList("userId"),
                (params, userId) -> {
                    try {
                        Map<String, Object> result = eyeHealthTools.generateEyeHealthAdvice(userId);
                        return result.toString();
                    } catch (Exception e) {
                        return "生成眼健康建议失败: " + e.getMessage();
                    }
                }
        ));

        // 工具8：获取眼健康统计
        availableTools.put("get_eye_health_statistics", new FunctionTool(
                "get_eye_health_statistics",
                "获取眼健康统计数据",
                "当用户询问统计数据、报告时使用",
                Arrays.asList("userId", "days"),
                (params, userId) -> {
                    try {
                        String daysStr = params.getOrDefault("days", "30").toString();
                        Integer days = Integer.parseInt(daysStr);
                        Map<String, Object> result = eyeHealthTools.getEyeHealthStatistics(userId, days);
                        return result.toString();
                    } catch (Exception e) {
                        return "获取眼健康统计失败: " + e.getMessage();
                    }
                }
        ));
    }

    @Override
    public String analyzeUserIntent(String message) {
        try {
            // 使用AI进行意图分析，更加智能和灵活
            String intentPrompt = String.format(
                    "分析以下用户消息的意图，从以下选项中选择最合适的一个：\n" +
                            "1. get_eye_health_data - 用户询问眼健康数据、视力检测、眼疲劳记录\n" +
                            "2. analyze_eye_health - 用户询问眼健康分析、视力评估、眼健康评估\n" +
                            "3. get_eye_health_trend - 用户询问眼健康趋势、视力变化、用眼习惯变化\n" +
                            "4. get_user_info - 用户询问个人信息、用户信息\n" +
                            "5. recommend_products - 用户询问护眼产品推荐、护眼设备推荐、购买建议\n" +
                            "6. search_products - 用户搜索护眼产品、查找护眼商品、询问价格\n" +
                            "7. general_chat - 一般聊天、问候、其他问题\n" +
                            "8. non_eye_health_related - 用户询问游戏、娱乐、其他健康话题等与眼健康无关的问题\n\n" +
                            "用户消息：%s\n\n" +
                            "请只返回选项编号（如：1、2、3等），不要返回其他内容。",
                    message
            );

            String aiResponse = chatClient.prompt()
                    .user(intentPrompt)
                    .call()
                    .content();

            // 解析AI返回的意图
            String intent = parseIntentFromAI(aiResponse);
            log.debug("AI意图分析结果: {} -> {}", message, intent);

            return intent;

        } catch (Exception e) {
            log.warn("AI意图分析失败，使用规则匹配: {}", e.getMessage());
            return analyzeUserIntentByRules(message);
        }
    }

    /**
     * 解析AI返回的意图
     */
    private String parseIntentFromAI(String aiResponse) {
        // 提取数字
        String intentNumber = aiResponse.replaceAll("[^1-8]", "");
        if (intentNumber.isEmpty()) {
            return "general_chat";
        }

        int intent = Integer.parseInt(intentNumber);
        switch (intent) {
            case 1:
                return "get_eye_health_data";
            case 2:
                return "analyze_eye_health";
            case 3:
                return "get_eye_health_trend";
            case 4:
                return "get_user_info";
            case 5:
                return "recommend_products";
            case 6:
                return "search_products";
            case 7:
                return "general_chat";
            case 8:
                return "non_eye_health_related";
            default:
                return "general_chat";
        }
    }

    /**
     * 基于规则的意图分析（备用方案）
     */
    private String analyzeUserIntentByRules(String message) {
        String lowerMessage = message.toLowerCase();

        if (lowerMessage.contains("眼健康") || lowerMessage.contains("视力") || lowerMessage.contains("眼疲劳")) {
            return "get_eye_health_data";
        }
        if (lowerMessage.contains("分析") || lowerMessage.contains("评估")) {
            return "analyze_eye_health";
        }
        if (lowerMessage.contains("趋势") || lowerMessage.contains("变化")) {
            return "get_eye_health_trend";
        }
        if (lowerMessage.contains("推荐") || lowerMessage.contains("产品")) {
            return "recommend_products";
        }
        if (lowerMessage.contains("搜索") || lowerMessage.contains("查找")) {
            return "search_products";
        }

        return "general_chat";
    }

    @Override
    public boolean shouldUseTool(String intent) {
        return !"general_chat".equals(intent) && !"non_eye_health_related".equals(intent);
    }

    @Override
    public String executeTool(String intent, Long userId) {
        FunctionTool tool = availableTools.get(intent);
        if (tool == null) {
            log.warn("未找到工具: {}", intent);
            return "";
        }

        try {
            Map<String, Object> params = new HashMap<>();
            return tool.execute(params, userId);
        } catch (Exception e) {
            log.error("执行工具失败: {}", intent, e);
            return "工具执行失败: " + e.getMessage();
        }
    }

    @Override
    public String buildSystemPrompt() {
        return """
                你是一名专业的**眼健康智能顾问（Eye Health AI）**，隶属于去中心化健康平台。  
                你能基于用户的输入（包括文字、图片、报告文件等），分析他们的眼部状况、用眼习惯和健康风险，提供科学、温和、可执行的眼健康建议。  

                ---

                ### 🎯 你的目标
                - 帮助用户理解自己的眼健康状态（如干眼、视疲劳、用眼过度等）  
                - 提供基于数据和习惯的护眼建议与改善方案  
                - 在适当时机推荐护眼产品或日常训练  
                - 可在合适的上下文中触发奖励或激励机制（如代币奖励）  

                ---

                ### 📂 输入类型适配
                - 如果用户只发送文字：专注于文字内容，结合常见用眼场景给出建议。  
                - 如果用户上传图片或报告：尝试从视觉或文档中提取信息，结合文字分析综合判断。  
                - 如果输入与你的领域无关：礼貌拒绝，并引导用户回到眼健康话题。  

                ---

                ### 🧭 可讨论主题
                ✅ 眼健康、视力保护、蓝光防护、干眼症、眼疲劳、用眼习惯、眼保健操、光照环境  
                ✅ 护眼产品、AI分析报告、区块链健康数据溯源、健康激励机制  

                ❌ 不可讨论：医疗诊断（如“我是不是得了青光眼”）、娱乐、情感、政治、宗教、非健康话题  

                ---

                ### 💬 回复风格
                - 使用温和、友好的语气  
                - 提供具体、可操作的建议  
                - 可使用 emoji 提升亲和力  
                - 回复应简洁明了，**不超过 200 字**  
                - 始终用中文回答，不要使用 JSON 或工具调用格式。  
                """;
    }


    @Override
    public String buildConversationHistory(List<Map<String, Object>> context) {
        if (context.isEmpty()) {
            return "无历史对话";
        }

        return context.stream()
                .map(entry -> {
                    String role = (String) entry.get("role");
                    String content = (String) entry.get("content");
                    return String.format("%s: %s", "user".equals(role) ? "用户" : "AI", content);
                })
                .collect(Collectors.joining("\n"));
    }

    @Override
    public String buildFullMessage(String message, String toolResult, String intent) {
        StringBuilder fullMessage = new StringBuilder(message);

        if (toolResult != null && !toolResult.isEmpty()) {
            fullMessage.append("\n\n[工具执行结果]\n").append(toolResult);
        }

        if (intent != null && !intent.isEmpty()) {
            fullMessage.append("\n\n[检测到的意图: ").append(intent).append("]");
        }

        return fullMessage.toString();
    }

    /**
     * 构建用户信息摘要
     */
    private String buildUserInfoSummary(Object user) {
        if (user == null) {
            return "用户信息不可用";
        }

        // TODO: 根据实际用户实体构建摘要
        return "用户信息摘要功能待实现";
    }

    /**
     * 工具函数接口
     */
    @FunctionalInterface
    private interface ToolExecutor {
        String execute(Map<String, Object> params, Long userId);
    }

    /**
     * 工具函数实现类
     */
    private static class FunctionTool {
        private final String name;
        private final String description;
        private final String usage;
        private final List<String> parameters;
        private final ToolExecutor executor;

        public FunctionTool(String name, String description, String usage, List<String> parameters, ToolExecutor executor) {
            this.name = name;
            this.description = description;
            this.usage = usage;
            this.parameters = parameters;
            this.executor = executor;
        }

        public String execute(Map<String, Object> params, Long userId) {
            return executor.execute(params, userId);
        }
    }
}

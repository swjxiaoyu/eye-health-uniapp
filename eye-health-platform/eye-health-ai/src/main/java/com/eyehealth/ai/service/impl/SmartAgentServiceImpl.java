package com.eyehealth.ai.service.impl;



import com.eyehealth.ai.service.SmartAgentService;
import com.eyehealth.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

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
        try {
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

            // 4. 调用AI流式生成
            return chatClient.prompt()
                    .user(finalPrompt)
                    .stream()
                    .content()
                    .map(content -> {
                        // 直接使用返回的内容
                        if (content == null || content.isEmpty()) {
                            return null;
                        }
                        
                        // 过滤掉控制字符
                        String cleanContent = content.trim();
                        if (cleanContent.isEmpty()) {
                            return null;
                        }

                        // ✅ 使用 ServerSentEvent<String> 包装
                        return ServerSentEvent.<String>builder(cleanContent)
                                .event("message")
                                .id(String.valueOf(System.currentTimeMillis()))
                                .retry(Duration.ofSeconds(3))
                                .build();
                    })
                    .filter(event -> event != null) // 过滤掉空的响应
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
    public void saveToSessionContext(Long sessionId, String userMessage, String aiResponse, String toolResult, String intent) {
        try {
            // 空值检查
            if (userMessage == null) userMessage = "";
            if (aiResponse == null) aiResponse = "";
            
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
        } catch (Exception e) {
            log.error("保存会话上下文失败", e);
        }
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
            Arrays.asList("days"),
             (params, userId) -> {
                 String daysStr = params.getOrDefault("days", "7").toString();
                 int days = Integer.parseInt(daysStr);
                 // TODO: 实现获取眼健康记录
                 return "眼健康数据获取功能待实现";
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
            Arrays.asList("days"),
             (params, userId) -> {
                 String daysStr = params.getOrDefault("days", "30").toString();
                 int days = Integer.parseInt(daysStr);
                 // TODO: 实现眼健康数据分析
                 return "眼健康数据分析功能待实现";
             }
        ));

        // 工具4：获取眼健康趋势
        availableTools.put("get_eye_health_trend", new FunctionTool(
            "get_eye_health_trend",
            "获取眼健康趋势分析",
            "当用户询问眼健康趋势、视力变化、用眼习惯变化时使用",
            Arrays.asList("days"),
             (params, userId) -> {
                 String daysStr = params.getOrDefault("days", "60").toString();
                 int days = Integer.parseInt(daysStr);
                 // TODO: 实现眼健康趋势分析
                 return "眼健康趋势分析功能待实现";
             }
        ));

        // 工具5：推荐护眼产品
        availableTools.put("recommend_products", new FunctionTool(
            "recommend_products",
            "推荐护眼相关产品",
            "当用户询问护眼产品推荐、护眼设备推荐、购买建议时使用",
            Arrays.asList("keyword", "category", "limit"),
             (params, userId) -> {
                 String keyword = params.getOrDefault("keyword", "").toString();
                 String category = params.getOrDefault("category", "").toString();
                 String limitStr = params.getOrDefault("limit", "5").toString();
                 int limit = Integer.parseInt(limitStr);
                 
                 // TODO: 实现产品推荐
                 return "护眼产品推荐功能待实现";
             }
        ));

        // 工具6：搜索产品
        availableTools.put("search_products", new FunctionTool(
            "search_products",
            "搜索特定产品",
            "当用户询问特定产品、品牌、价格时使用",
            Arrays.asList("keyword", "maxPrice", "brand"),
            (params, userId) -> {
                String keyword = params.getOrDefault("keyword", "").toString();
                String maxPrice = params.getOrDefault("maxPrice", "").toString();
                String brand = params.getOrDefault("brand", "").toString();
                
                // TODO: 实现产品搜索
                return "产品搜索功能待实现";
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
            case 1: return "get_eye_health_data";
            case 2: return "analyze_eye_health";
            case 3: return "get_eye_health_trend";
            case 4: return "get_user_info";
            case 5: return "recommend_products";
            case 6: return "search_products";
            case 7: return "general_chat";
            case 8: return "non_eye_health_related";
            default: return "general_chat";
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
                你是一名专业的**眼健康智能顾问（Eye Health AI）**，致力于帮助用户保护和改善眼部健康。
                
                **重要：请直接提供文本回复，不要使用JSON格式或工具调用。**

                ### 你的职责
                1. 分析用户的眼部状况（如干眼、疲劳、用眼过度等）
                2. 提供科学、温和、可执行的眼健康建议
                3. 推荐适合的护眼产品或练习
                4. 帮助用户养成良好的用眼习惯

                ### 可讨论主题
                ✅ 眼疲劳、干眼症、视力保护、蓝光防护、用眼习惯、眼保健操、光照环境
                ✅ 护眼产品推荐、眼健康数据分析、用眼时长管理
                
                ❌ 不可提供医疗诊断，只提供健康建议

                ### 回复风格
                - 使用温和、友好的语调
                - 提供实用、具体的建议
                - 适当使用emoji增强可读性
                - 回复要简洁明了，不超过200字
                
                请用中文回复，直接回答问题，不要使用任何JSON或工具调用格式。""";
    }

    @Override
    public String buildConversationHistory(List<Map<String, Object>> context) {
        if (context == null || context.isEmpty()) {
            return "无历史对话";
        }
        
        return context.stream()
                .filter(entry -> entry != null) // 过滤掉 null entry
                .map(entry -> {
                    String role = (String) entry.get("role");
                    String content = (String) entry.get("content");
                    
                    // 处理 null 值
                    if (role == null) role = "unknown";
                    if (content == null) content = "(无内容)";
                    
                    return String.format("%s: %s", "user".equals(role) ? "用户" : "AI", content);
                })
                .filter(s -> s != null && !s.isEmpty()) // 过滤掉空字符串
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
        
        try {
            // 使用反射获取用户信息
            String nickname = getFieldValue(user, "nickname");
            String phone = getFieldValue(user, "phone");
            String email = getFieldValue(user, "email");
            
            StringBuilder summary = new StringBuilder();
            summary.append("用户信息：");
            
            if (nickname != null && !nickname.isEmpty()) {
                summary.append("\n昵称：").append(nickname);
            }
            
            if (phone != null && !phone.isEmpty()) {
                summary.append("\n手机：").append(maskPhone(phone));
            }
            
            if (email != null && !email.isEmpty()) {
                summary.append("\n邮箱：").append(maskEmail(email));
            }
            
            if (summary.length() == 5) { // 只有"用户信息："这5个字符
                return "用户信息不可用";
            }
            
            return summary.toString();
        } catch (Exception e) {
            log.error("构建用户信息摘要失败", e);
            return "用户信息摘要生成失败";
        }
    }
    
    /**
     * 获取字段值
     */
    private String getFieldValue(Object obj, String fieldName) {
        try {
            var field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            Object value = field.get(obj);
            return value != null ? value.toString() : null;
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * 脱敏手机号
     */
    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
    
    /**
     * 脱敏邮箱
     */
    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return email;
        }
        String[] parts = email.split("@");
        if (parts[0].length() <= 2) {
            return email;
        }
        return parts[0].substring(0, 2) + "***@" + parts[1];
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

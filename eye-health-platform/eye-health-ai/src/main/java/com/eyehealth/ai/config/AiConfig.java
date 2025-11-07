package com.eyehealth.ai.config;

import org.springframework.ai.chat.client.ChatClient;
// import org.springframework.ai.embedding.EmbeddingModel;
// import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * AI配置类
 * 配置阿里云通义千问AI客户端
 */
@Configuration
public class AiConfig {

    @Value("sk-be2b51c0bafa458f8d20a19187be9201")
    private String apiKey;


    // 注释掉DashScopeAgent配置，因为当前项目不需要Agent功能
    // @Bean
    // public DashScopeAgent dashScopeAgent(DashScopeAgentApi dashscopeAgentApi) {
    //     return new DashScopeAgent(dashscopeAgentApi);
    // }

    /*@Bean
    public DashScopeApi dashScopeApi() {
        return DashScopeApi.builder().apiKey(apiKey).build();
    }*/

    /**
     * 配置ChatClient Bean
     */
    @Bean
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder) {
        return chatClientBuilder.build();
    }

    /*@Bean
    public EmbeddingModel embeddingModel() {
        System.out.println("开始初始化EmbeddingModel");
        return new DashScopeEmbeddingModel(dashScopeApi());
    }*/

    // 向量数据库相关配置已注释
    /*
    // 备用内存存储配置，当Redis不可用时使用
    @Bean
    @Qualifier("fallbackVectorStore")
    public org.springframework.ai.vectorstore.SimpleVectorStore fallbackVectorStore(EmbeddingModel embeddingModel) {
        try {
            System.out.println("创建备用内存向量存储");
            SimpleVectorStore simpleVectorStore = SimpleVectorStore.builder(embeddingModel).build();

            // 添加睡眠健康相关的文档
            List<org.springframework.ai.document.Document> documents = List.of(
                    new org.springframework.ai.document.Document("睡眠健康知识库：\n" +
                            "1. 睡眠时长：成年人每晚需要7-9小时的睡眠\n" +
                            "2. 睡眠质量：深度睡眠占总睡眠时间的20-25%\n" +
                            "3. 睡眠环境：保持卧室温度在18-22度，湿度在50-60%\n" +
                            "4. 睡前习惯：睡前1小时避免使用电子设备\n" +
                            "5. 睡眠姿势：侧卧或仰卧有助于脊椎健康\n" +
                            "6. 睡眠障碍：失眠、睡眠呼吸暂停等需要专业治疗\n" +
                            "7. 睡眠产品：合适的枕头、床垫对睡眠质量很重要\n" +
                            "8. 睡眠监测：使用智能设备监测睡眠数据有助于改善睡眠质量"),

                    new org.springframework.ai.document.Document("睡眠产品推荐：\n" +
                            "1. 智能手环：监测心率、睡眠阶段、运动数据\n" +
                            "2. 睡眠枕头：记忆棉、乳胶枕等材质有助于颈椎健康\n" +
                            "3. 香薰机：薰衣草、洋甘菊等精油有助于放松\n" +
                            "4. 遮光窗帘：阻挡光线，营造良好睡眠环境\n" +
                            "5. 白噪音机：帮助入眠，改善睡眠质量\n" +
                            "6. 智能床垫：可调节硬度，适应不同睡眠需求"),

                    new org.springframework.ai.document.Document("睡眠改善建议：\n" +
                            "1. 规律作息：每天固定时间睡觉和起床\n" +
                            "2. 睡前放松：阅读、冥想、听轻音乐\n" +
                            "3. 避免刺激：睡前4小时避免咖啡因和酒精\n" +
                            "4. 适度运动：白天适量运动有助于夜间睡眠\n" +
                            "5. 饮食调节：晚餐不宜过饱，避免辛辣食物\n" +
                            "6. 心理调节：学会压力管理，保持心情愉悦")
            );

            simpleVectorStore.add(documents);
            System.out.println("备用内存向量存储初始化完成，添加了" + documents.size() + "个文档");
            return simpleVectorStore;
        } catch (Exception e) {
            System.err.println("备用向量存储初始化失败: " + e.getMessage());
            throw new RuntimeException("备用向量存储初始化失败", e);
        }
    }
    */
}


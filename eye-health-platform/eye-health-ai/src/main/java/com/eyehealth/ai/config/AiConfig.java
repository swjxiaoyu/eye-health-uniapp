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


    /**
     * 配置ChatClient Bean
     */
    @Bean
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder) {
        return chatClientBuilder.build();
    }


}


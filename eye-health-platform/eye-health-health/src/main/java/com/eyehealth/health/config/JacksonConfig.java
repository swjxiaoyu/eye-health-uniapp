package com.eyehealth.health.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Jackson配置类，用于处理LocalDateTime的序列化和反序列化
 */
@Configuration
public class JacksonConfig {

    private static final String DATE_TIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";

    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        
        // 配置LocalDateTime的序列化格式
        javaTimeModule.addSerializer(LocalDateTime.class, 
            new LocalDateTimeSerializer(DateTimeFormatter.ofPattern(DATE_TIME_FORMAT)));
        
        // 配置LocalDateTime的反序列化格式，支持多种格式（包括ISO 8601带毫秒和时区）
        javaTimeModule.addDeserializer(LocalDateTime.class, 
            new LocalDateTimeDeserializer() {
                @Override
                public LocalDateTime deserialize(com.fasterxml.jackson.core.JsonParser parser, 
                    com.fasterxml.jackson.databind.DeserializationContext context) 
                    throws java.io.IOException {
                    String dateStr = parser.getText();
                    try {
                        // 尝试解析ISO 8601格式（带毫秒和时区）
                        if (dateStr.endsWith("Z")) {
                            return java.time.ZonedDateTime.parse(dateStr).toLocalDateTime();
                        }
                        // 尝试解析带毫秒的格式
                        if (dateStr.contains(".")) {
                            return LocalDateTime.parse(dateStr, 
                                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS"));
                        }
                        // 默认格式
                        return LocalDateTime.parse(dateStr, 
                            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
                    } catch (Exception e) {
                        // 如果所有格式都失败，抛出异常
                        throw new com.fasterxml.jackson.databind.exc.InvalidFormatException(
                            parser, e.getMessage(), dateStr, LocalDateTime.class);
                    }
                }
            });
        
        mapper.registerModule(javaTimeModule);
        
        return mapper;
    }
}

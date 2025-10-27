package com.eyehealth.ai.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.ZSetOperations;

/**
 * Redis配置类
 * 为眼健康平台提供Redis缓存支持
 */
@Configuration
public class RedisConfig {

    /*private static final Logger logger = LoggerFactory.getLogger(RedisConfig.class);

    @Value("${spring.redis.host:localhost}")
    private String host;
    
    @Value("${spring.redis.port:6379}")
    private int port;
    
    @Value("${spring.redis.database:0}")
    private int database;
    
    @Value("${spring.redis.timeout:5000}")
    private long timeout;

    *//**
     * 配置RedisTemplate
     * 支持Object类型的序列化存储
     *//*
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory redisConnectionFactory) {
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(redisConnectionFactory);
        
        // 设置key序列化方式
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        redisTemplate.setHashKeySerializer(new StringRedisSerializer());
        
        // 设置value序列化方式
        redisTemplate.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        redisTemplate.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
        
        redisTemplate.afterPropertiesSet();
        
        logger.info("RedisTemplate配置完成，host: {}, port: {}, database: {}", host, port, database);
        return redisTemplate;
    }

    *//**
     * 配置StringRedisTemplate
     * 专门用于字符串操作，性能更好
     *//*
    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory redisConnectionFactory) {
        StringRedisTemplate stringRedisTemplate = new StringRedisTemplate();
        stringRedisTemplate.setConnectionFactory(redisConnectionFactory);
        
        logger.info("StringRedisTemplate配置完成");
        return stringRedisTemplate;
    }

    *//**
     * 配置Redis操作工具类
     * 提供便捷的Redis操作方法
     *//*
    @Bean
    public RedisOperationsHelper redisOperationsHelper(RedisTemplate<String, Object> redisTemplate, StringRedisTemplate stringRedisTemplate) {
        return new RedisOperationsHelper(redisTemplate, stringRedisTemplate);
    }

    *//**
     * Redis操作工具类
     * 封装常用的Redis操作
     *//*
    public static class RedisOperationsHelper {
        private final RedisTemplate<String, Object> redisTemplate;
        private final StringRedisTemplate stringRedisTemplate;
        private final ValueOperations<String, Object> valueOps;
        private final HashOperations<String, String, Object> hashOps;
        private final ListOperations<String, Object> listOps;
        private final SetOperations<String, Object> setOps;
        private final ZSetOperations<String, Object> zSetOps;

        public RedisOperationsHelper(RedisTemplate<String, Object> redisTemplate, StringRedisTemplate stringRedisTemplate) {
            this.redisTemplate = redisTemplate;
            this.stringRedisTemplate = stringRedisTemplate;
            this.valueOps = redisTemplate.opsForValue();
            this.hashOps = redisTemplate.opsForHash();
            this.listOps = redisTemplate.opsForList();
            this.setOps = redisTemplate.opsForSet();
            this.zSetOps = redisTemplate.opsForZSet();
        }

        // 字符串操作
        public void set(String key, Object value) {
            valueOps.set(key, value);
        }

        public void set(String key, Object value, long timeout) {
            valueOps.set(key, value, timeout, java.util.concurrent.TimeUnit.SECONDS);
        }

        public Object get(String key) {
            return valueOps.get(key);
        }

        public void delete(String key) {
            redisTemplate.delete(key);
        }

        // Hash操作
        public void hSet(String key, String field, Object value) {
            hashOps.put(key, field, value);
        }

        public Object hGet(String key, String field) {
            return hashOps.get(key, field);
        }

        public java.util.Map<String, Object> hGetAll(String key) {
            return hashOps.entries(key);
        }

        // List操作
        public void lPush(String key, Object value) {
            listOps.leftPush(key, value);
        }

        public Object lPop(String key) {
            return listOps.leftPop(key);
        }

        // Set操作
        public void sAdd(String key, Object value) {
            setOps.add(key, value);
        }

        public boolean sIsMember(String key, Object value) {
            return setOps.isMember(key, value);
        }

        // ZSet操作
        public void zAdd(String key, Object value, double score) {
            zSetOps.add(key, value, score);
        }

        public java.util.Set<Object> zRange(String key, long start, long end) {
            return zSetOps.range(key, start, end);
        }

        // 字符串模板操作
        public void stringSet(String key, String value) {
            stringRedisTemplate.opsForValue().set(key, value);
        }

        public String stringGet(String key) {
            return stringRedisTemplate.opsForValue().get(key);
        }

        // 获取原始模板
        public RedisTemplate<String, Object> getRedisTemplate() {
            return redisTemplate;
        }

        public StringRedisTemplate getStringRedisTemplate() {
            return stringRedisTemplate;
        }
    }*/
}
package com.nancy.config;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {
    /*
    * 自定义RedisTemplate配置，统一序列化规则
    *
    * */
    @Bean
    public RedisTemplate<String,Object> redisTemplate(RedisConnectionFactory redisConnectionFactory){
        //1.创建RedisTemplate对象，指定键为String类型，值为Object类型
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        //2.设置Redis连接工厂
        redisTemplate.setConnectionFactory(redisConnectionFactory);
        //3.配置键（key）的序列化机器：StringRedisSerializer
        StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();

        //key类型的键序列化
        redisTemplate.setKeySerializer(stringRedisSerializer);

        //Hash类型的键序列化
        redisTemplate.setHashKeySerializer(stringRedisSerializer);
        //4.配置值（value）的序列化机器:GenericJackson2JsonRedisSerializer
        GenericJackson2JsonRedisSerializer jsonRedisSerializer = new GenericJackson2JsonRedisSerializer(getObjectMapper());
        //Value类型的键序列化
        redisTemplate.setValueSerializer(jsonRedisSerializer);
        //HashValue类型的键序列化
        redisTemplate.setHashValueSerializer(jsonRedisSerializer);
        //5.初始化RedisTemplate(必须调用，否则配置不生效)
        redisTemplate.afterPropertiesSet();
        return redisTemplate;
    }

    /*
    * 配置StringRedisTemplate(专门处理String类型)
    * */
    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory redisConnectionFactory) {
        StringRedisTemplate stringRedisTemplate = new StringRedisTemplate();
        stringRedisTemplate.setConnectionFactory(redisConnectionFactory);

        //StringRedisTemplate默认键值都是StringRedisSerializer，无需额外配置
        return stringRedisTemplate;
    }
        //关键：让 ObjectMapper 支持 LocalDateTime + 保留类型信息（不变成 LinkedHashMap）
       private ObjectMapper getObjectMapper(){
            ObjectMapper objectMapper = new ObjectMapper();

            //1.注册Java8时间模块
        objectMapper.registerModule(new JavaTimeModule());
            //2.忽略不存在的字段
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,false);
            //3.核心：开启类型信息，序列化存入@class,反序列化自动转User
        objectMapper.activateDefaultTyping(
                LaissezFaireSubTypeValidator.instance,
                ObjectMapper.DefaultTyping.NON_FINAL,
                JsonTypeInfo.As.PROPERTY
        );
        return objectMapper;
        }
    }

package com.sky.config;


import lombok.val;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfiguration {
    @Bean
    public RedisTemplate redisTemplate(RedisConnectionFactory redisConnectionFactory){
        //创建Redis对象
        val redisTemplate = new RedisTemplate<>();
        //设置Redis对象的连接工厂对象
        redisTemplate.setConnectionFactory(redisConnectionFactory);
        //自定义序列化
        redisTemplate.setKeySerializer(new StringRedisSerializer()
        );
        return redisTemplate;
    }
}

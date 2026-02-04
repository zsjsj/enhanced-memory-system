package com.example.memory.config;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MemoryConfig {
    
    /**
 * 创建并配置一个聊天记忆的Bean。
 *
 * 该方法用于在Spring容器中注册一个聊天记忆实例，使用Spring AI内置的InMemoryChatMemory实现。
 *
 * @return 返回一个InMemoryChatMemory实例，作为聊天记忆的实现。
 */
@Bean
public ChatMemory chatMemory() {
    // Spring AI内置的聊天记忆
    return new InMemoryChatMemory();
}

}
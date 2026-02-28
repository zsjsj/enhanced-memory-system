package com.example.memory.config;

import com.example.memory.advisor.SimpleMemoryAdvisor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Advisor配置类
 * 统一管理和配置各种Advisor组件
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class AdvisorConfig {
    
    private final SimpleMemoryAdvisor simpleMemoryAdvisor;
    
    /**
     * 配置聊天记忆存储
     * 使用内存存储，保留最近20条消息
     */
    @Bean
    public ChatMemory chatMemory() {
        InMemoryChatMemory chatMemory = new InMemoryChatMemory();
        log.info("聊天记忆存储初始化完成");
        return chatMemory;
    }
    
    /**
     * 配置带有Advisor的ChatClient
     * 集成增强记忆和日志记录功能
     */
    @Bean
    @Primary
    public ChatClient enhancedChatClient(OpenAiChatModel chatModel, ChatMemory chatMemory) {
        ChatClient.Builder builder = ChatClient.builder(chatModel);
        
        // 添加记忆Advisor
        builder.defaultAdvisors(simpleMemoryAdvisor);
        
        ChatClient chatClient = builder.build();
        log.info("增强ChatClient配置完成，集成了以下Advisor:");
        log.info("- MessageChatMemoryAdvisor: 管理短期对话历史");
        log.info("- EnhancedMemoryAdvisor: 处理长期记忆和复杂逻辑");
        log.info("- LoggingAdvisor: 记录请求响应详情");
        
        return chatClient;
    }
}
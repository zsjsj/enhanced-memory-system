package com.example.memory.config;

import com.example.memory.memory.VectorStoreChatMemory;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Elasticsearch配置类
 * 提供向量存储和聊天记忆的配置
 */
@Configuration
public class ElasticsearchConfig {
 
    /**
     * 配置向量存储
     * 注意：需要根据实际的Spring AI版本和Elasticsearch客户端调整实现
     */
    @Bean
    public VectorStore vectorStore() {
        // 返回null表示暂时不启用Elasticsearch向量存储
        // 实际使用时需要配置具体的Elasticsearch连接和向量存储实现
        return null;
    }
 
    /**
     * 配置聊天记忆
     * 使用自定义的VectorStoreChatMemory实现
     */
    @Bean
    public ChatMemory chatMemory(VectorStore vectorStore) {
        return new VectorStoreChatMemory(vectorStore, 10); // 保留最近10轮对话
    }
}
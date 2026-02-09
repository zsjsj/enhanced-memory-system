package com.example.memory.config;

import com.example.memory.memory.VectorStoreChatMemory;
import org.elasticsearch.client.RestClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.elasticsearch.ElasticsearchVectorStore;
import org.springframework.ai.vectorstore.elasticsearch.ElasticsearchVectorStoreOptions;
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
    public VectorStore vectorStore(RestClient restClient,
                                   EmbeddingModel embeddingModel) {
        ElasticsearchVectorStoreOptions options = new ElasticsearchVectorStoreOptions();
        options.setIndexName("chat_memory_index");
        return ElasticsearchVectorStore.builder(restClient, embeddingModel)
                .options(options)
                .initializeSchema(true)
                .build();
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
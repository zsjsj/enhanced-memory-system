package com.example.memory.config;

import com.example.memory.memory.VectorStoreChatMemory;
import org.elasticsearch.client.RestClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.transformers.TransformersEmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.elasticsearch.ElasticsearchVectorStore;
import org.springframework.ai.vectorstore.elasticsearch.ElasticsearchVectorStoreOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import lombok.extern.slf4j.Slf4j;

/**
 * Elasticsearch配置类
 * 提供向量存储和聊天记忆的配置
 */
@Configuration
@Slf4j
public class ElasticsearchConfig {
 
    /**
     * 配置向量存储
     * 注意：需要根据实际的Spring AI版本和Elasticsearch客户端调整实现
     */
    @Bean
    @DependsOn("embeddingModel")
    public VectorStore vectorStore(RestClient restClient,
                                   EmbeddingModel embeddingModel) {
        try {
            log.info("开始初始化Elasticsearch向量存储...");
            
            ElasticsearchVectorStoreOptions options = new ElasticsearchVectorStoreOptions();
            options.setIndexName("chat_memory_index");
            
            ElasticsearchVectorStore vectorStore = ElasticsearchVectorStore.builder(restClient, embeddingModel)
                    .options(options)
                    .initializeSchema(true)
                    .build();
            
            log.info("Elasticsearch向量存储初始化完成，索引名: chat_memory_index");
            return vectorStore;
            
        } catch (Exception e) {
            log.error("Elasticsearch向量存储初始化失败: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to initialize Elasticsearch vector store", e);
        }
    }

    @Bean
    public EmbeddingModel embeddingModel() {
        TransformersEmbeddingModel transformersEmbeddingModel = new TransformersEmbeddingModel();
        transformersEmbeddingModel.setModelResource("classpath:models/all-MiniLM-L6-v2/");
    return transformersEmbeddingModel;
    }
    /**
     * 配置聊天记忆
     * 使用自定义的VectorStoreChatMemory实现
     */
    @Bean
    @DependsOn("vectorStore")
    public ChatMemory chatMemory(VectorStore vectorStore) {
        log.info("初始化VectorStore聊天记忆...");
        VectorStoreChatMemory chatMemory = new VectorStoreChatMemory(vectorStore, 10);
        log.info("VectorStore聊天记忆初始化完成");
        return chatMemory;
    }
}
package com.example.memory.config;

import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.client.RestClient;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.elasticsearch.ElasticsearchVectorStore;
import org.springframework.ai.vectorstore.elasticsearch.ElasticsearchVectorStoreOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import com.example.memory.memory.EnhancedMemoryManager;

/**
 * Elasticsearch 初始化组件
 * 确保在应用启动时正确初始化向量存储索引
 */
@Slf4j
@Component
public class ElasticsearchInitializer implements CommandLineRunner {

    @Autowired(required = false)
    private RestClient restClient;

    @Autowired(required = false)
    private EmbeddingModel embeddingModel;

    @Autowired(required = false)
    private VectorStore vectorStore;

    @Autowired(required = false)
    private EnhancedMemoryManager memoryManager;

    @Override
    public void run(String... args) throws Exception {
        try {
            log.info("开始Elasticsearch初始化检查...");

            // 检查必要组件是否存在
            if (restClient == null) {
                log.warn("RestClient未配置，跳过Elasticsearch初始化");
                return;
            }

            if (embeddingModel == null) {
                log.warn("EmbeddingModel未配置，跳过Elasticsearch初始化");
                return;
            }

            // 如果VectorStore已经存在，检查其状态
            if (vectorStore != null) {
                log.info("VectorStore已存在，检查索引状态...");
                // 可以在这里添加索引状态检查逻辑
            } else {
                log.info("VectorStore不存在，创建新的向量存储...");
                createVectorStore();
            }

            // 检查VectorStore可用性
            if (memoryManager != null) {
                memoryManager.checkVectorStoreAvailability();
                log.info("VectorStore可用性状态: {}", memoryManager.isVectorStoreAvailable());
            }

            log.info("Elasticsearch初始化检查完成");

        } catch (Exception e) {
            log.error("Elasticsearch初始化失败: {}", e.getMessage(), e);
            // 不抛出异常，让应用继续启动
        }
    }

    private void createVectorStore() {
        try {
            ElasticsearchVectorStoreOptions options = new ElasticsearchVectorStoreOptions();
            options.setIndexName("chat_memory_index");

            ElasticsearchVectorStore newVectorStore = ElasticsearchVectorStore.builder(restClient, embeddingModel)
                    .options(options)
                    .initializeSchema(true)
                    .build();

            log.info("成功创建Elasticsearch向量存储，索引名: chat_memory_index");

        } catch (Exception e) {
            log.error("创建向量存储失败: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create vector store", e);
        }
    }
}
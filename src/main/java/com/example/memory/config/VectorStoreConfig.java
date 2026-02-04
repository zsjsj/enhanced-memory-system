package com.example.memory.config;

import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class VectorStoreConfig {
    
    // 移除手动配置，使用Spring Boot自动配置
    // Elasticsearch向量存储将通过application.yml中的配置自动创建
    
    // 如果需要自定义配置，可以在这里添加@Bean方法
    // 但现在我们依赖Spring AI的自动配置功能
}
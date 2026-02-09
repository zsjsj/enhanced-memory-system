package com.example.memory.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;

import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAIConfig {
    @Bean
    public EmbeddingModel embeddingModel(@Autowired OpenAiApi openAiApi) {
        return new OpenAiEmbeddingModel(openAiApi);
    }
}

package com.example.memory.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Slf4j
@Configuration
public class DeepSeekConfig {

    @Value("${spring.ai.openai.api-key}")
    private String deepSeekApiKey;

    @Value("${spring.ai.openai.base-url:https://api.deepseek.com/v1}")
    private String baseUrl;

    @Value("${spring.ai.openai.chat.options.model:deepseek-chat}")
    private String model;

    @Value("${spring.ai.openai.chat.options.temperature:0.7}")
    private Double temperature;

    @Value("${spring.ai.openai.chat.options.max-tokens:2000}")
    private Integer maxTokens;

    /**
     * 配置DeepSeek OpenAI API客户端
     */
    @Bean
    public OpenAiApi openAiApi() {
        log.info("初始化DeepSeek API客户端，baseUrl: {}, model: {}", baseUrl, model);
        return  new OpenAiApi(baseUrl,deepSeekApiKey);
    }

    /**
     * 配置DeepSeek聊天模型
     */
    @Bean
    public OpenAiChatModel deepSeekChatModel(OpenAiApi openAiApi) {
        OpenAiChatOptions options = OpenAiChatOptions.builder()
            .withModel(model)
            .withTemperature(temperature.floatValue())
            .withMaxTokens(maxTokens)
            .build();

        OpenAiChatModel chatModel = new OpenAiChatModel(openAiApi, options);
//        OpenAiChatModel chatModel = OpenAiChatModel.builder()
//                .openAiApi(openAiApi)
//                .defaultOptions(options)
//                .build();
        log.info("DeepSeek聊天模型配置完成: model={}, temperature={}, maxTokens={}", 
                model, temperature, maxTokens);
        return chatModel;
    }

    /**
     * 配置DeepSeek ChatClient（主Bean）
     */
    @Bean
    @Primary
    public ChatClient deepSeekChatClient(OpenAiChatModel deepSeekChatModel) {
        ChatClient chatClient = ChatClient.builder(deepSeekChatModel).build();
        log.info("DeepSeek ChatClient配置完成");
        return chatClient;
    }
}
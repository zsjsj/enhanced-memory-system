package com.example.memory.service;

import org.springframework.ai.chat.client.ChatClient;
import com.example.memory.memory.EnhancedMemoryManager;
import com.example.memory.model.ChatMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class EnhancedChatService {
    
    @Autowired
    private EnhancedMemoryManager memoryManager;
    
    @Autowired
    private ChatClient chatClient;
    
    /**
     * 增强记忆的聊天服务
     */
    public String chatWithEnhancedMemory(String sessionId, String userMessage) {
        try {
            // 1. 获取相关记忆
            List<ChatMessage> shortTermMemory = memoryManager.getShortTermMemory(sessionId);
            List<Document> longTermMemory = memoryManager.getRelevantLongTermMemory(sessionId, userMessage);
            String sessionSummary = memoryManager.getSessionSummary(sessionId);
            
            // 2. 构建增强的提示词
            String enhancedPrompt = buildEnhancedPrompt(
                userMessage, shortTermMemory, longTermMemory, sessionSummary
            );
            
            log.debug("增强后的提示词长度: {}", enhancedPrompt.length());
            
            // 3. 调用DeepSeek API
            String assistantResponse = chatClient.prompt()
                .user(enhancedPrompt)
                .call()
                .content();
            
            // 4. 创建消息对象
            ChatMessage userMsg = new ChatMessage("user", userMessage);
            userMsg.setImportance(calculateMessageImportance(userMessage));
            
            ChatMessage assistantMsg = new ChatMessage("assistant", assistantResponse);
            assistantMsg.setImportance(calculateMessageImportance(assistantResponse));
            
            // 5. 更新记忆
            memoryManager.updateShortTermMemory(sessionId, userMsg, assistantMsg);
            
            // 6. 保存重要对话到长期记忆
            memoryManager.saveImportantConversation(sessionId, userMessage, assistantResponse);
            
            return assistantResponse;
            
        } catch (Exception e) {
            log.error("增强记忆聊天失败: {}", e.getMessage(), e);
            return "抱歉，处理您的请求时出现了问题。";
        }
    }


    public String chatWithEnhancedMemoryAdvisor(String sessionId, String userMessage) {
        try {
//            // 1. 获取相关记忆
//            List<ChatMessage> shortTermMemory = memoryManager.getShortTermMemory(sessionId);
//            List<Document> longTermMemory = memoryManager.getRelevantLongTermMemory(sessionId, userMessage);
//            String sessionSummary = memoryManager.getSessionSummary(sessionId);
//
//            // 2. 构建增强的提示词
//            String enhancedPrompt = buildEnhancedPrompt(
//                    userMessage, shortTermMemory, longTermMemory, sessionSummary
//            );
//
//            log.debug("增强后的提示词长度: {}", enhancedPrompt.length());

            // 3. 调用DeepSeek API
            String assistantResponse = chatClient.prompt()
                    .user(userMessage)
                    .advisors(advisorSpec -> advisorSpec.param("sessionId", sessionId))
                    .call()
                    .content();

            // 4. 创建消息对象
            ChatMessage userMsg = new ChatMessage("user", userMessage);
            userMsg.setImportance(calculateMessageImportance(userMessage));

            ChatMessage assistantMsg = new ChatMessage("assistant", assistantResponse);
            assistantMsg.setImportance(calculateMessageImportance(assistantResponse));

            // 5. 更新记忆
            memoryManager.updateShortTermMemory(sessionId, userMsg, assistantMsg);

            // 6. 保存重要对话到长期记忆
            memoryManager.saveImportantConversation(sessionId, userMessage, assistantResponse);

            return assistantResponse;

        } catch (Exception e) {
            log.error("增强记忆聊天失败: {}", e.getMessage(), e);
            return "抱歉，处理您的请求时出现了问题。";
        }
    }
    /**
     * 简化的聊天服务（不使用增强记忆）
     * 用于对比测试
     */
    public String chatWithoutMemory(String userMessage) {
        try {
            log.debug("处理无记忆聊天请求: {}", userMessage);

            String response = chatClient.prompt()
                    .user(userMessage)
                    .call()
                    .content();

            return response;

        } catch (Exception e) {
            log.error("无记忆聊天失败: {}", e.getMessage(), e);
            return "抱歉，处理您的请求时出现了问题。";
        }
    }
    /**
     * 构建增强提示词
     */
    private String buildEnhancedPrompt(String currentMessage,
                                      List<ChatMessage> shortTermMemory,
                                      List<Document> longTermMemory,
                                      String sessionSummary) {
        
        StringBuilder promptBuilder = new StringBuilder();
        
        // 添加会话摘要
        if (sessionSummary != null && !sessionSummary.isEmpty()) {
            promptBuilder.append("会话摘要：\n")
                        .append(sessionSummary)
                        .append("\n\n");
        }
        
        // 添加长期记忆（相关历史信息）
        if (!longTermMemory.isEmpty()) {
            promptBuilder.append("相关历史信息：\n");
            for (int i = 0; i < longTermMemory.size(); i++) {
                Document doc = longTermMemory.get(i);
                promptBuilder.append(i + 1)
                           .append(". ")
                           .append(doc.getText())
                           .append("\n");
            }
            promptBuilder.append("\n");
        }
        
        // 添加短期记忆（最近对话）
        if (!shortTermMemory.isEmpty()) {
            promptBuilder.append("最近对话：\n");
            shortTermMemory.forEach(msg -> 
                promptBuilder.append(msg.getRole())
                           .append(": ")
                           .append(msg.getContent())
                           .append("\n")
            );
            promptBuilder.append("\n");
        }
        
        // 添加当前问题
        promptBuilder.append("当前问题：")
                    .append(currentMessage)
                    .append("\n\n请基于以上上下文回答：");
        
        return promptBuilder.toString();
    }
    
    /**
     * 计算消息重要性（简化实现）
     */
    private double calculateMessageImportance(String message) {
        // 基于消息长度和关键词
        double lengthFactor = Math.min(message.length() / 200.0, 1.0);

        // 检测疑问词
        boolean hasQuestion = message.contains("?") ||
                             message.contains("吗") ||
                             message.contains("如何") ||
                             message.contains("什么") ||
                             message.contains("为什么");

        double questionFactor = hasQuestion ? 0.3 : 0.1;

        // 检测重要性关键词
        String[] importantWords = {"重要", "紧急", "关键", "必须", "一定要"};
        double keywordFactor = 0.0;
        for (String word : importantWords) {
            if (message.contains(word)) {
                keywordFactor += 0.1;
            }
        }

        return Math.min(lengthFactor + questionFactor + keywordFactor, 1.0);
    }
    
    /**
     * 获取会话历史
     */
    public List<ChatMessage> getConversationHistory(String sessionId) {
        return memoryManager.getShortTermMemory(sessionId);
    }
    
    /**
     * 清除会话记忆
     */
    public void clearConversationMemory(String sessionId) {
        memoryManager.clearSessionMemory(sessionId);
    }
    
    /**
     * 生成会话报告
     */
    public String generateConversationReport(String sessionId) {
        List<ChatMessage> history = getConversationHistory(sessionId);
        String summary = memoryManager.getSessionSummary(sessionId);
        
        StringBuilder report = new StringBuilder();
        report.append("=== 会话报告 ===\n");
        report.append("会话ID: ").append(sessionId).append("\n");
        report.append("消息总数: ").append(history.size()).append("\n");
        report.append("会话摘要: ").append(summary).append("\n\n");
        
        report.append("对话历史:\n");
        for (int i = 0; i < history.size(); i++) {
            ChatMessage msg = history.get(i);
            report.append(String.format("[%d] %s (重要性: %.2f): %s\n", 
                i + 1, msg.getRole(), msg.getImportance(), msg.getContent()));
        }
        
        return report.toString();
    }
}
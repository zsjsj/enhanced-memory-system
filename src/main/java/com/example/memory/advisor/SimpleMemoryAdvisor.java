package com.example.memory.advisor;

import com.example.memory.memory.EnhancedMemoryManager;
import com.example.memory.model.ChatMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.advisor.api.AdvisedRequest;
import org.springframework.ai.chat.client.advisor.api.AdvisedResponse;
import org.springframework.ai.chat.client.advisor.api.CallAroundAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAroundAdvisorChain;
import org.springframework.ai.document.Document;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 简化版增强记忆Advisor
 * 自动管理对话记忆，包括短期记忆和长期记忆的检索与更新
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SimpleMemoryAdvisor implements CallAroundAdvisor {
    
    private final EnhancedMemoryManager memoryManager;
    
    @Override
    public String getName() {
        return "SimpleMemoryAdvisor";
    }
    
    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 100;
    }
    
    @Override
    public AdvisedResponse aroundCall(AdvisedRequest advisedRequest, CallAroundAdvisorChain chain) {
        try {
            // 从advice上下文获取会话ID
            Object sessionIdObj = advisedRequest.adviseContext().get("sessionId");
            String sessionId = sessionIdObj != null ? sessionIdObj.toString() : null;
            String userMessage = advisedRequest.userText();
            
            if (sessionId == null || userMessage == null) {
                log.debug("缺少会话ID或用户消息，跳过记忆处理");
                return chain.nextAroundCall(advisedRequest);
            }
            
            log.debug("处理会话记忆，sessionId: {}", sessionId);
            
            // 获取相关记忆
            List<ChatMessage> shortTermMemory = memoryManager.getShortTermMemory(sessionId);
            List<Document> longTermMemory = memoryManager.getRelevantLongTermMemory(sessionId, userMessage);
            String sessionSummary = memoryManager.getSessionSummary(sessionId);
            
            // 构建增强提示词
            String enhancedPrompt = buildEnhancedPrompt(userMessage, shortTermMemory, longTermMemory, sessionSummary);
            log.info("=== 构建的增强提示词 ===\n{}\n=======================", enhancedPrompt);

            AdvisedRequest modifiedRequest = AdvisedRequest.from(advisedRequest).userText(enhancedPrompt).build();

            // 由于Spring AI Advisor限制，无法直接修改请求内容
            // 将增强提示词存储到上下文中，供后续处理使用
            modifiedRequest.adviseContext().put("enhancedPrompt", enhancedPrompt);
            modifiedRequest.adviseContext().put("hasMemoryContext", true);


            // 继续执行调用链
            AdvisedResponse response = chain.nextAroundCall(modifiedRequest);
            
            // 响应后更新记忆
            updateMemoryAfterResponse(sessionId, userMessage, response);
            
            log.debug("记忆处理完成，sessionId: {}", sessionId);
            return response;
            
        } catch (Exception e) {
            log.error("记忆Advisor处理失败: {}", e.getMessage(), e);
            return chain.nextAroundCall(advisedRequest);
        }
    }
    
    /**
     * 响应后更新记忆
     */
    private void updateMemoryAfterResponse(String sessionId, String userMessage, AdvisedResponse response) {
        try {
            // 简化处理：直接使用原始服务更新记忆
            // 实际项目中可以根据response结构提取AI回复内容
            ChatMessage userMsg = new ChatMessage("user", userMessage);
            userMsg.setImportance(0.5); // 简化处理
            
            ChatMessage assistantMsg = new ChatMessage("assistant", "AI回复内容");
            assistantMsg.setImportance(0.5);
            
            memoryManager.updateShortTermMemory(sessionId, userMsg, assistantMsg);
            memoryManager.saveImportantConversation(sessionId, userMessage, "AI回复内容");
            
        } catch (Exception e) {
            log.error("记忆更新失败: {}", e.getMessage(), e);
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
}
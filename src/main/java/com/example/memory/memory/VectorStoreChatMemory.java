package com.example.memory.memory;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 基于VectorStore的聊天记忆实现
 * 注意：这是一个示例实现，实际使用时需要根据具体的VectorStore实现进行调整
 */
@Slf4j
public class VectorStoreChatMemory implements ChatMemory {
    
    private final VectorStore vectorStore;
    private final int maxMessages;
    private final String sessionIdPrefix;
    
    public VectorStoreChatMemory(VectorStore vectorStore, int maxMessages) {
        this.vectorStore = vectorStore;
        this.maxMessages = maxMessages;
        this.sessionIdPrefix = "chat_memory_";
    }
    
    @Override
    public List<Message> get(String conversationId, int maxMessages) {
        try {
            if (vectorStore == null) {
                log.debug("VectorStore为空，无法检索聊天记忆");
                return new ArrayList<>();
            }

      // 执行搜索请求
            SearchRequest searchRequest = SearchRequest.builder().query(conversationId).topK(10).build();


            List<Document> documents = vectorStore.similaritySearch(searchRequest);

            // 解析结果并转换为Message对象
            List<Message> messages = documents.stream().map(
                    document -> documentToMessage(document)
                    ).collect(Collectors.toList());


            log.debug("从VectorStore检索到{}条聊天记忆", messages.size());
            return messages;

        } catch (Exception e) {
            log.error("从VectorStore获取聊天记忆失败: {}", e.getMessage());
            return new ArrayList<>();
        }
    }


    @Override
    public void add(String conversationId, List<Message> messages) {
        try {
            if (vectorStore == null) {
                log.debug("VectorStore为空，跳过消息添加");
                return;
            }
            
            String sessionId = sessionIdPrefix + conversationId;
            List<Document> documents = new ArrayList<>();
            
            for (Message message : messages) {
                Map<String, Object> metadata = new HashMap<>();
                metadata.put("session_id", sessionId);
                metadata.put("role", message.getClass().getSimpleName());
                metadata.put("timestamp", LocalDateTime.now().toString());
                metadata.put("message_type", "chat");
                
                Document document = new Document(message.getText(), metadata);
                documents.add(document);
            }
            
            vectorStore.add(documents);
            log.debug("添加了{}条消息到VectorStore记忆中", documents.size());
            
        } catch (Exception e) {
            log.error("添加消息到VectorStore记忆失败: {}", e.getMessage());
        }
    }



    @Override
    public void clear(String conversationId) {
        // VectorStore通常不支持直接删除特定会话的数据
        // 这里可以考虑标记删除或在应用层面处理
        log.warn("VectorStoreChatMemory不支持直接清除特定会话记忆");
    }
    
    /**
     * 将Document转换为Message
     */
    private Message documentToMessage(Document document) {
        String role = (String) document.getMetadata().get("role");
        String content = document.getText();
        
        switch (role) {
            case "UserMessage":
                return new UserMessage(content);
            case "AssistantMessage":
                return new AssistantMessage(content);
            default:
                return new UserMessage(content); // 默认作为用户消息
        }
    }
    
    /**
     * 解析时间戳
     */
    private LocalDateTime parseTimestamp(Object timestampObj) {
        if (timestampObj instanceof String) {
            try {
                return LocalDateTime.parse((String) timestampObj);
            } catch (Exception e) {
                return LocalDateTime.now();
            }
        } else if (timestampObj instanceof LocalDateTime) {
            return (LocalDateTime) timestampObj;
        }
        return LocalDateTime.now();
    }
}
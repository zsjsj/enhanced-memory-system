package com.example.memory.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ChatMessage {
    private String role;      // user/assistant/system
    private String content;
    private LocalDateTime timestamp;
    private Double importance; // 重要性评分，0-1
    
    public ChatMessage() {
        this.timestamp = LocalDateTime.now();
    }
    
    public ChatMessage(String role, String content) {
        this.role = role;
        this.content = content;
        this.timestamp = LocalDateTime.now();
        this.importance = 0.5; // 默认重要性
    }
}
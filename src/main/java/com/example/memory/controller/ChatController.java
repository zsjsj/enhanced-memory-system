package com.example.memory.controller;

import com.example.memory.model.ChatMessage;
import com.example.memory.service.EnhancedChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/chat")
@Tag(name = "增强记忆聊天API", description = "提供增强记忆功能的聊天服务")
public class ChatController {
    
    @Autowired
    private EnhancedChatService chatService;
    
    @PostMapping("/send")
    @Operation(summary = "发送消息", description = "发送消息并获取增强记忆的回复")
    public ResponseEntity<Map<String, Object>> sendMessage(
            @Parameter(description = "会话ID", required = true)
            @RequestParam String sessionId,
            
            @Parameter(description = "用户消息", required = true)
            @RequestBody(required = false) Map<String, Object> request) {
        
        String message = null;
        if (request != null && request.containsKey("message")) {
            Object messageObj = request.get("message");
            message = messageObj != null ? messageObj.toString() : "";
        }
        
        // 验证必要参数
        if (message == null || message.trim().isEmpty()) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("error", "消息内容不能为空");
            return ResponseEntity.badRequest().body(errorResult);
        }
        
        log.info("收到聊天请求，sessionId: {}, message: {}", sessionId, message);
        
        long startTime = System.currentTimeMillis();
        String response = chatService.chatWithEnhancedMemory(sessionId, message);
        long endTime = System.currentTimeMillis();
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", response);
        result.put("sessionId", sessionId);
        result.put("processingTime", endTime - startTime);
        
        log.info("聊天处理完成，耗时: {}ms", endTime - startTime);
        
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/history/{sessionId}")
    @Operation(summary = "获取会话历史", description = "获取指定会话的历史记录")
    public ResponseEntity<Map<String, Object>> getHistory(
            @Parameter(description = "会话ID", required = true)
            @PathVariable String sessionId) {
        
        List<ChatMessage> history = chatService.getConversationHistory(sessionId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("sessionId", sessionId);
        result.put("history", history);
        result.put("count", history.size());
        
        return ResponseEntity.ok(result);
    }
    
    @DeleteMapping("/clear/{sessionId}")
    @Operation(summary = "清除会话记忆", description = "清除指定会话的所有记忆")
    public ResponseEntity<Map<String, Object>> clearMemory(
            @Parameter(description = "会话ID", required = true)
            @PathVariable String sessionId) {
        
        chatService.clearConversationMemory(sessionId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "会话记忆已清除");
        result.put("sessionId", sessionId);
        
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/report/{sessionId}")
    @Operation(summary = "生成会话报告", description = "生成会话的详细报告")
    public ResponseEntity<Map<String, Object>> generateReport(
            @Parameter(description = "会话ID", required = true)
            @PathVariable String sessionId) {
        
        String report = chatService.generateConversationReport(sessionId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("sessionId", sessionId);
        result.put("report", report);
        
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查服务是否正常运行")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "UP");
        result.put("service", "Enhanced Memory Chat Service");
        result.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.ok(result);
    }
}
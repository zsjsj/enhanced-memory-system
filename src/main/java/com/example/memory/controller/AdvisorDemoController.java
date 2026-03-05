package com.example.memory.controller;

import com.example.memory.service.EnhancedChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Advisor模式演示控制器
 * 展示如何使用Advisor自动管理对话记忆
 */
@Slf4j
@RestController
@RequestMapping("/api/advisor-demo")
@Tag(name = "Advisor模式演示", description = "展示Advisor自动管理对话记忆的功能")
@RequiredArgsConstructor
public class AdvisorDemoController {
    
    private final EnhancedChatService chatService;
    
    @PostMapping("/chat-with-memory")
    @Operation(summary = "带记忆的聊天", description = "使用Advisor自动管理记忆的聊天接口")
    public ResponseEntity<Map<String, Object>> chatWithMemory(
            @Parameter(description = "会话ID", required = true)
            @RequestParam String sessionId,
            
            @Parameter(description = "用户消息", required = true)
            @RequestBody Map<String, Object> request) {
        
        String message = (String) request.get("message");
        if (message == null || message.trim().isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "消息不能为空");
            return ResponseEntity.badRequest().body(error);
        }
        
        log.info("Advisor模式聊天请求 - sessionId: {}, message: {}", sessionId, message);
        
        long startTime = System.currentTimeMillis();
        String response = chatService.chatWithEnhancedMemoryAdvisor(sessionId, message);
        long endTime = System.currentTimeMillis();
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", response);
        result.put("sessionId", sessionId);
        result.put("processingTime", endTime - startTime);
        result.put("mode", "advisor-based-memory");
        
        log.info("Advisor模式聊天完成 - 耗时: {}ms", endTime - startTime);
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/chat-without-memory")
    @Operation(summary = "无记忆的聊天", description = "不使用记忆功能的普通聊天接口")
    public ResponseEntity<Map<String, Object>> chatWithoutMemory(
            @Parameter(description = "用户消息", required = true)
            @RequestBody Map<String, Object> request) {
        
        String message = (String) request.get("message");
        if (message == null || message.trim().isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "消息不能为空");
            return ResponseEntity.badRequest().body(error);
        }
        
        log.info("无记忆聊天请求 - message: {}", message);
        
        long startTime = System.currentTimeMillis();
        String response = chatService.chatWithoutMemory(message);
        long endTime = System.currentTimeMillis();
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", response);
        result.put("processingTime", endTime - startTime);
        result.put("mode", "no-memory");
        
        log.info("无记忆聊天完成 - 耗时: {}ms", endTime - startTime);
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/multi-turn-demo")
    @Operation(summary = "多轮对话演示", description = "演示多轮对话中记忆的自动管理")
    public ResponseEntity<Map<String, Object>> multiTurnDemo(
            @Parameter(description = "会话ID", required = true)
            @RequestParam String sessionId,
            
            @Parameter(description = "对话轮次", required = true)
            @RequestBody Map<String, Object> request) {
        
        @SuppressWarnings("unchecked")
        java.util.List<String> messages = (java.util.List<String>) request.get("messages");
        
        if (messages == null || messages.isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", "消息列表不能为空");
            return ResponseEntity.badRequest().body(error);
        }
        
        log.info("多轮对话演示开始 - sessionId: {}, 轮次: {}", sessionId, messages.size());
        
        Map<String, Object> result = new HashMap<>();
        java.util.List<Map<String, Object>> conversation = new java.util.ArrayList<>();
        
        long totalStartTime = System.currentTimeMillis();
        
        for (int i = 0; i < messages.size(); i++) {
            String message = messages.get(i);
            long startTime = System.currentTimeMillis();
            
            String response = chatService.chatWithEnhancedMemoryAdvisor(sessionId, message);
            
            long endTime = System.currentTimeMillis();
            
            Map<String, Object> turn = new HashMap<>();
            turn.put("turn", i + 1);
            turn.put("userMessage", message);
            turn.put("aiResponse", response);
            turn.put("processingTime", endTime - startTime);
            
            conversation.add(turn);
            log.info("第{}轮对话完成 - 耗时: {}ms", i + 1, endTime - startTime);
        }
        
        long totalEndTime = System.currentTimeMillis();
        
        result.put("success", true);
        result.put("sessionId", sessionId);
        result.put("conversation", conversation);
        result.put("totalTurns", messages.size());
        result.put("totalProcessingTime", totalEndTime - totalStartTime);
        result.put("mode", "multi-turn-advisor-memory");
        
        log.info("多轮对话演示完成 - 总耗时: {}ms", totalEndTime - totalStartTime);
        return ResponseEntity.ok(result);
    }
}
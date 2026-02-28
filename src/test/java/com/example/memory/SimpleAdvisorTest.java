package com.example.memory;

import com.example.memory.service.EnhancedChatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class SimpleAdvisorTest {

    @Autowired
    private EnhancedChatService chatService;

    @Test
    public void testBasicFunctionality() {
        // 测试基础聊天功能
        String response = chatService.chatWithoutMemory("你好");
        assertNotNull(response);
        assertFalse(response.isEmpty());
        System.out.println("基础响应: " + response);
        System.out.println("=== 基础功能测试通过 ===");
    }

    @Test
    public void testMemoryAwareChat() {
        String sessionId = "simple-test-" + System.currentTimeMillis();
        
        // 测试带记忆的聊天
        String response = chatService.chatWithEnhancedMemory(sessionId, "我的名字是李四");
        assertNotNull(response);
        assertFalse(response.isEmpty());
        System.out.println("记忆响应: " + response);
        System.out.println("=== 记忆功能测试通过 ===");
    }
}
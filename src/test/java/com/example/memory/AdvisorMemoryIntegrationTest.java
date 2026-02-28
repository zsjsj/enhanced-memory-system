package com.example.memory;

import com.example.memory.service.EnhancedChatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class AdvisorMemoryIntegrationTest {

    @Autowired
    private EnhancedChatService chatService;

    @Test
    public void testAdvisorBasedMemoryChat() {
        String sessionId = "test-session-" + System.currentTimeMillis();
        
        // 第一轮对话
        String response1 = chatService.chatWithEnhancedMemory(sessionId, "你好，我叫张三");
        assertNotNull(response1);
        assertFalse(response1.isEmpty());
        System.out.println("第一轮响应: " + response1);
        
        // 第二轮对话 - 测试记忆是否生效
        String response2 = chatService.chatWithEnhancedMemory(sessionId, "还记得我的名字吗？");
        assertNotNull(response2);
        assertFalse(response2.isEmpty());
        System.out.println("第二轮响应: " + response2);
        
        // 验证AI应该能记住用户的名字
        assertTrue(response2.contains("张三") || 
                  response2.toLowerCase().contains("zhang") ||
                  response2.contains("你叫") ||
                  response2.contains("记得"),
                  "AI应该能够记住用户的名字");
        
        System.out.println("=== Advisor模式记忆测试通过 ===");
    }

    @Test
    public void testCompareWithAndWithoutMemory() {
        String sessionId = "compare-session-" + System.currentTimeMillis();
        
        // 使用记忆的对话
        String responseWithMemory = chatService.chatWithEnhancedMemory(sessionId, "我喜欢编程");
        System.out.println("带记忆响应: " + responseWithMemory);
        
        // 不使用记忆的对话（相同问题）
        String responseWithoutMemory = chatService.chatWithoutMemory("我喜欢编程");
        System.out.println("无记忆响应: " + responseWithoutMemory);
        
        // 验证两个响应都应该有效
        assertNotNull(responseWithMemory);
        assertNotNull(responseWithoutMemory);
        assertFalse(responseWithMemory.isEmpty());
        assertFalse(responseWithoutMemory.isEmpty());
        
        System.out.println("=== 对比测试完成 ===");
    }

    @Test
    public void testMultipleRoundsMemory() {
        String sessionId = "multi-round-session-" + System.currentTimeMillis();
        
        // 多轮对话测试
        String[] questions = {
            "我是一名软件工程师",
            "我主要使用Java语言",
            "我现在在北京工作",
            "你能总结一下关于我的信息吗？"
        };
        
        System.out.println("=== 多轮对话测试开始 ===");
        for (int i = 0; i < questions.length; i++) {
            String response = chatService.chatWithEnhancedMemory(sessionId, questions[i]);
            System.out.println("第" + (i + 1) + "轮: " + questions[i]);
            System.out.println("AI回复: " + response);
            System.out.println("---");
        }
        System.out.println("=== 多轮对话测试结束 ===");
    }
}
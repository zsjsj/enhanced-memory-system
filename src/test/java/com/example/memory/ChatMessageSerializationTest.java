package com.example.memory;

import com.example.memory.model.ChatMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class ChatMessageSerializationTest {

    @Test
    public void testChatMessageSerialization() throws Exception {
        // 创建测试对象
        ChatMessage msg = new ChatMessage("user", "测试消息");
        msg.setImportance(0.8);
        
        // 测试序列化
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.activateDefaultTyping(
            mapper.getPolymorphicTypeValidator(),
            ObjectMapper.DefaultTyping.NON_FINAL
        );
        
        String json = mapper.writeValueAsString(msg);
        System.out.println("序列化结果: " + json);
        
        // 测试反序列化
        ChatMessage deserialized = mapper.readValue(json, ChatMessage.class);
        assertEquals(msg.getRole(), deserialized.getRole());
        assertEquals(msg.getContent(), deserialized.getContent());
        assertEquals(msg.getImportance(), deserialized.getImportance());
        assertNotNull(deserialized.getTimestamp());
    }
    
    @Test
    public void testListSerialization() throws Exception {
        // 创建测试列表
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new ChatMessage("user", "消息1"));
        messages.add(new ChatMessage("assistant", "回复1"));
        
        // 测试序列化
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.activateDefaultTyping(
            mapper.getPolymorphicTypeValidator(),
            ObjectMapper.DefaultTyping.NON_FINAL
        );
        
        String json = mapper.writeValueAsString(messages);
        System.out.println("列表序列化结果: " + json);
        
        // 测试反序列化
        List<?> deserialized = mapper.readValue(json, List.class);
        assertFalse(deserialized.isEmpty());
        assertTrue(deserialized.get(0) instanceof Map); // 应该是Map形式
        
        // 手动转换测试
        List<ChatMessage> convertedMessages = new ArrayList<>();
        for (Object item : deserialized) {
            if (item instanceof Map) {
                Map<String, Object> map = (Map<String, Object>) item;
                ChatMessage msg = new ChatMessage();
                msg.setRole((String) map.get("role"));
                msg.setContent((String) map.get("content"));
                convertedMessages.add(msg);
            }
        }
        
        assertEquals(2, convertedMessages.size());
        assertEquals("user", convertedMessages.get(0).getRole());
        assertEquals("消息1", convertedMessages.get(0).getContent());
    }
}
package com.example.memory;

import com.example.memory.model.ChatMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.*;

public class SerializationDemo {
    public static void main(String[] args) throws Exception {
        System.out.println("=== 测试ChatMessage序列化修复 ===");
        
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
        
        System.out.println("1. 单个对象序列化:");
        String json = mapper.writeValueAsString(msg);
        System.out.println("序列化结果: " + json);
        
        // 测试反序列化
        ChatMessage deserialized = mapper.readValue(json, ChatMessage.class);
        System.out.println("反序列化结果 - 角色: " + deserialized.getRole() + 
                          ", 内容: " + deserialized.getContent() + 
                          ", 重要性: " + deserialized.getImportance());
        
        System.out.println("\n2. 列表序列化:");
        // 创建测试列表
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(new ChatMessage("user", "消息1"));
        messages.add(new ChatMessage("assistant", "回复1"));
        
        String listJson = mapper.writeValueAsString(messages);
        System.out.println("列表序列化结果: " + listJson);
        
        // 测试列表反序列化
        List<?> deserializedList = mapper.readValue(listJson, List.class);
        System.out.println("列表大小: " + deserializedList.size());
        System.out.println("第一个元素类型: " + deserializedList.get(0).getClass().getName());
        
        // 手动转换演示
        System.out.println("\n3. 手动类型转换演示:");
        List<ChatMessage> convertedMessages = new ArrayList<>();
        for (Object item : deserializedList) {
            if (item instanceof Map) {
                Map<String, Object> map = (Map<String, Object>) item;
                ChatMessage convertedMsg = new ChatMessage();
                convertedMsg.setRole((String) map.get("role"));
                convertedMsg.setContent((String) map.get("content"));
                
                Object importanceObj = map.get("importance");
                if (importanceObj instanceof Number) {
                    convertedMsg.setImportance(((Number) importanceObj).doubleValue());
                }
                
                convertedMessages.add(convertedMsg);
            }
        }
        
        System.out.println("转换后消息数量: " + convertedMessages.size());
        for (int i = 0; i < convertedMessages.size(); i++) {
            ChatMessage m = convertedMessages.get(i);
            System.out.println("消息" + (i+1) + ": " + m.getRole() + " - " + m.getContent());
        }
        
        System.out.println("\n=== 测试完成 ===");
    }
}
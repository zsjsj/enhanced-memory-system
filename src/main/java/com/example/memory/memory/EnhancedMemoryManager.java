package com.example.memory.memory;

import com.example.memory.model.ChatMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
// import org.springframework.ai.vectorstore.elasticsearch.ElasticsearchVectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Component
public class EnhancedMemoryManager {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired(required = false)
    private VectorStore vectorStore;
    
    private boolean vectorStoreAvailable = false;
    
    // 移除ChatClient的字段依赖，改为方法参数传递
    // private ChatClient chatClient;
    
    @Value("${memory.short-term.max-messages:10}")
    private int maxShortTermMessages;
    
    @Value("${memory.short-term.ttl-hours:24}")
    private int shortTermTTLHours;
    
    @Value("${memory.long-term.similarity-threshold:0.5}")
    private double similarityThreshold;
    
    @Value("${memory.long-term.top-k:5}")
    private int topK;
    
    // 短期记忆键名生成
    private String getShortTermMemoryKey(String sessionId) {
        return String.format("chat:memory:short:%s", sessionId);
    }
    
    // 会话摘要键名生成
    private String getSessionSummaryKey(String sessionId) {
        return String.format("chat:memory:summary:%s", sessionId);
    }
    
    // 消息计数键名
    private String getMessageCountKey(String sessionId) {
        return String.format("chat:memory:count:%s", sessionId);
    }
    
    /**
     * 获取短期记忆（最近N条对话）
     */
    @SuppressWarnings("unchecked")
    public List<ChatMessage> getShortTermMemory(String sessionId) {
        try {
            String key = getShortTermMemoryKey(sessionId);
            Object cached = redisTemplate.opsForValue().get(key);
            
            if (cached == null) {
                return new ArrayList<>();
            }
            
            // 尝试多种反序列化方式
            List<ChatMessage> result = new ArrayList<>();
            
            if (cached instanceof List<?>) {
                List<?> rawList = (List<?>) cached;
                for (Object item : rawList) {
                    ChatMessage msg = convertToChatMessageSafe(item);
                    if (msg != null) {
                        result.add(msg);
                    }
                }
            } else {
                // 单个对象的情况
                ChatMessage msg = convertToChatMessageSafe(cached);
                if (msg != null) {
                    result.add(msg);
                }
            }
            
            return result;
            
        } catch (Exception e) {
            log.warn("获取短期记忆失败: {}", e.getMessage());
            // 出现序列化错误时，清理有问题的缓存
            clearSessionCache(sessionId);
            return new ArrayList<>();
        }
    }
    
    /**
     * 安全地将对象转换为ChatMessage
     */
    private ChatMessage convertToChatMessageSafe(Object item) {
        try {
            if (item instanceof ChatMessage) {
                return (ChatMessage) item;
            } else if (item instanceof Map) {
                return convertMapToChatMessage((Map<String, Object>) item);
            } else if (item instanceof String) {
                // 尝试JSON字符串反序列化
                try {
                    ObjectMapper mapper = new ObjectMapper();
                    mapper.registerModule(new JavaTimeModule());
                    return mapper.readValue((String) item, ChatMessage.class);
                } catch (Exception jsonEx) {
                    log.debug("JSON反序列化失败: {}", jsonEx.getMessage());
                }
            }
        } catch (Exception e) {
            log.debug("转换ChatMessage失败: {}", e.getMessage());
        }
        return null;
    }
    
    /**
     * 从Map转换ChatMessage
     */
    private ChatMessage convertMapToChatMessage(Map<String, Object> map) {
        try {
            ChatMessage msg = new ChatMessage();
            msg.setRole(getStringValue(map.get("role")));
            msg.setContent(getStringValue(map.get("content")));
            
            // 处理时间戳
            Object timestampObj = map.get("timestamp");
            if (timestampObj instanceof String) {
                try {
                    msg.setTimestamp(java.time.LocalDateTime.parse((String) timestampObj));
                } catch (Exception e) {
                    msg.setTimestamp(java.time.LocalDateTime.now());
                }
            } else if (timestampObj instanceof java.time.LocalDateTime) {
                msg.setTimestamp((java.time.LocalDateTime) timestampObj);
            } else {
                msg.setTimestamp(java.time.LocalDateTime.now());
            }
            
            // 处理重要性
            Object importanceObj = map.get("importance");
            if (importanceObj instanceof Number) {
                msg.setImportance(((Number) importanceObj).doubleValue());
            } else if (importanceObj instanceof String) {
                try {
                    msg.setImportance(Double.parseDouble((String) importanceObj));
                } catch (NumberFormatException e) {
                    msg.setImportance(0.5);
                }
            }
            
            return msg;
        } catch (Exception e) {
            log.debug("Map转换失败: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 安全获取字符串值
     */
    private String getStringValue(Object obj) {
        return obj != null ? obj.toString() : "";
    }
    
    /**
     * 清理会话缓存
     */
    private void clearSessionCache(String sessionId) {
        try {
            redisTemplate.delete(getShortTermMemoryKey(sessionId));
            redisTemplate.delete(getSessionSummaryKey(sessionId));
            redisTemplate.delete(getMessageCountKey(sessionId));
            log.info("已清理会话缓存: {}", sessionId);
        } catch (Exception e) {
            log.error("清理缓存失败: {}", e.getMessage());
        }
    }
    
    /**
     * 更新短期记忆
     */
    public void updateShortTermMemory(String sessionId, ChatMessage userMessage, 
                                     ChatMessage assistantMessage) {
        try {
            String key = getShortTermMemoryKey(sessionId);
            
            // 获取现有记忆
            List<ChatMessage> messages = getShortTermMemory(sessionId);
            
            // 添加新消息
            messages.add(userMessage);
            messages.add(assistantMessage);
            
            // 保持最大数量限制
            if (messages.size() > maxShortTermMessages * 2) {
                messages = messages.subList(messages.size() - maxShortTermMessages * 2, messages.size());
            }
            
            // 保存到Redis
            redisTemplate.opsForValue().set(key, messages);
            redisTemplate.expire(key, shortTermTTLHours, TimeUnit.HOURS);
            
            // 更新消息计数
            updateMessageCount(sessionId);
            
        } catch (Exception e) {
            log.error("更新短期记忆失败: {}", e.getMessage());
        }
    }
    
    /**
     * 获取相关长期记忆
     */
    public List<Document> getRelevantLongTermMemory(String sessionId, String query) {
        try {
            SearchRequest request = SearchRequest.builder().query(query)
                .topK(topK)
                .similarityThreshold(similarityThreshold)
                    .filterExpression(
                    String.format("session_id == \"%s\"", sessionId)  // 修正语法：使用 == 和双引号
                ).build();
            
            List<Document> documents = vectorStore.similaritySearch(request);
            
            // 更新访问计数
            updateMemoryAccessCount(documents);
            
            return documents;
            
        } catch (Exception e) {
            log.error("检索长期记忆失败: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * 保存到长期记忆
     */
    public void saveToLongTermMemory(String sessionId, String content, 
                                    String memoryType, Double importanceScore) {
        try {
            if (vectorStore == null) {
                log.warn("VectorStore未配置，无法保存长期记忆");
                return;
            }
            
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("session_id", sessionId);
            metadata.put("memory_type", memoryType);
            metadata.put("importance_score", importanceScore);
            metadata.put("created_at", LocalDateTime.now().toString());
            metadata.put("access_count", 0);
            
            Document document = new Document(content, metadata);
            vectorStore.add(List.of(document));
            
            log.debug("保存到长期记忆: session={}, type={}, score={}", 
                     sessionId, memoryType, importanceScore);
            
        } catch (Exception e) {
            log.error("保存长期记忆失败: {}", e.getMessage());
        }
    }
    
    /**
     * 保存重要对话
     */
    public void saveImportantConversation(String sessionId, String userMessage, 
                                         String assistantMessage) {
        try {
            double importance = calculateConversationImportance(userMessage, assistantMessage);
            
            if (importance > 0) { // 重要性阈值
                String combinedContent = String.format("用户: %s\n助手: %s", 
                                                     userMessage, assistantMessage);
                
                saveToLongTermMemory(sessionId, combinedContent, "CONVERSATION", importance);
            }
            
        } catch (Exception e) {
            log.error("保存重要对话失败: {}", e.getMessage());
        }
    }
    
    /**
     * 生成会话摘要
     */
    private void generateSessionSummary(String sessionId) {
        try {
            // 暂时禁用AI摘要生成功能，避免循环依赖
            // 在实际使用中可以通过服务层传入ChatClient来实现
            log.debug("会话摘要生成功能暂时禁用，sessionId: {}", sessionId);
            
            List<ChatMessage> messages = getShortTermMemory(sessionId);
            if (messages.isEmpty()) return;
            
            // 构建摘要提示词
            StringBuilder summaryPrompt = new StringBuilder();
            summaryPrompt.append("请为以下对话生成简洁的摘要：\n\n");
            
            messages.forEach(msg -> 
                summaryPrompt.append(msg.getRole())
                           .append(": ")
                           .append(msg.getContent())
                           .append("\n")
            );
            
            summaryPrompt.append("\n请用中文总结这段对话的主要内容：");
            
            // 调用AI生成摘要
//            String summary = chatClient.prompt()
//                .user(summaryPrompt.toString())
//                .call()
//                .content();
//            
//            // 保存摘要
//            String summaryKey = getSessionSummaryKey(sessionId);
//            redisTemplate.opsForValue().set(summaryKey, summary);
//            redisTemplate.expire(summaryKey, 30, TimeUnit.DAYS);
//            
//            log.debug("生成会话摘要: {}", summary);
            
        } catch (Exception e) {
            log.error("生成会话摘要失败: {}", e.getMessage());
        }
    }
    
    /**
     * 获取会话摘要
     */
    public String getSessionSummary(String sessionId) {
        try {
            String key = getSessionSummaryKey(sessionId);
            Object summary = redisTemplate.opsForValue().get(key);
            return summary != null ? summary.toString() : "";
        } catch (Exception e) {
            log.error("获取会话摘要失败: {}", e.getMessage());
            return "";
        }
    }
    
    /**
     * 计算对话重要性（简化版）
     */
    private double calculateConversationImportance(String userMessage, 
                                                  String assistantMessage) {
        // 简单实现：基于关键词检测
        Set<String> importantKeywords = Set.of(
            "重要", "关键", "决定", "决策", "选择", "方案", "计划",
            "important", "critical", "decision", "choose", "plan"
        );
        
        String combined = userMessage.toLowerCase() + " " + assistantMessage.toLowerCase();
        long keywordCount = importantKeywords.stream()
            .filter(keyword -> combined.contains(keyword.toLowerCase()))
            .count();
        
        // 基于回复长度
        double lengthScore = Math.min(assistantMessage.length() / 500.0, 1.0);
        
        // 综合评分
        return 0.3 * (keywordCount / 5.0) + 0.7 * lengthScore;
    }
    
    /**
     * 更新消息计数
     */
    private void updateMessageCount(String sessionId) {
        try {
            String key = getMessageCountKey(sessionId);
            Long count = redisTemplate.opsForValue().increment(key);
            
            // 每N条消息触发摘要生成
            if (count != null && count % 5 == 0) {
                generateSessionSummary(sessionId);
            }
            
            // 设置TTL
            redisTemplate.expire(key, 30, TimeUnit.DAYS);
            
        } catch (Exception e) {
            log.error("更新消息计数失败: {}", e.getMessage());
        }
    }
    
    /**
     * 更新记忆访问计数
     */
    private void updateMemoryAccessCount(List<Document> documents) {
        // 在实际生产中，这里可以更新数据库中的访问计数
        documents.forEach(doc -> {
            Map<String, Object> metadata = doc.getMetadata();
            Integer accessCount = (Integer) metadata.getOrDefault("access_count", 0);
            metadata.put("access_count", accessCount + 1);
            metadata.put("last_accessed_at", LocalDateTime.now().toString());
        });
    }
    
    /**
     * 清除会话记忆
     */
    public void clearSessionMemory(String sessionId) {
        try {
            // 清除短期记忆
            redisTemplate.delete(getShortTermMemoryKey(sessionId));
            
            // 清除摘要
            redisTemplate.delete(getSessionSummaryKey(sessionId));
            
            // 清除计数
            redisTemplate.delete(getMessageCountKey(sessionId));
            
            log.info("已清除会话记忆，sessionId: {}", sessionId);
            
        } catch (Exception e) {
            log.error("清除会话记忆失败: {}", e.getMessage());
        }
    }
    
    /**
     * 检查并更新VectorStore可用性状态
     */
    public void checkVectorStoreAvailability() {
        try {
            if (vectorStore != null) {
                // 尝试执行一个简单的操作来验证VectorStore是否工作正常
                vectorStore.similaritySearch(SearchRequest.builder().query("test").topK(1).build());
                vectorStoreAvailable = true;
                log.info("VectorStore连接正常");
            } else {
                vectorStoreAvailable = false;
                log.warn("VectorStore未配置");
            }
        } catch (Exception e) {
            vectorStoreAvailable = false;
            log.error("VectorStore连接异常: {}", e.getMessage());
        }
    }
    
    /**
     * 获取VectorStore可用性状态
     */
    public boolean isVectorStoreAvailable() {
        return vectorStoreAvailable;
    }
}
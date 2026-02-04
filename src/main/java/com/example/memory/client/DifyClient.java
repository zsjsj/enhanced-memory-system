package com.example.memory.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class DifyClient {
    
    @Value("${dify.api.url}")
    private String difyApiUrl;
    
    @Value("${dify.api.key}")
    private String apiKey;
    
    @Value("${dify.api.timeout:30000}")
    private int timeout;
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    public DifyClient() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * 调用Dify聊天API
     */
    public String chat(String sessionId, String message) {
        try {
            // 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);
            
            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("inputs", Map.of("query", message));
            requestBody.put("response_mode", "blocking");
            requestBody.put("user", sessionId);
            requestBody.put("conversation_id", sessionId);
            
            // 发送请求
            HttpEntity<Map<String, Object>> request = 
                new HttpEntity<>(requestBody, headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(
                difyApiUrl, request, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                // 解析响应
                JsonNode responseJson = objectMapper.readTree(response.getBody());
                String answer = responseJson.path("answer").asText();
                
                log.debug("Dify API调用成功，响应长度: {}", answer.length());
                return answer;
                
            } else {
                log.error("Dify API调用失败，状态码: {}", response.getStatusCode());
                return "调用AI服务失败，请稍后重试。";
            }
            
        } catch (Exception e) {
            log.error("调用Dify API异常: {}", e.getMessage(), e);
            return "系统处理异常，请稍后重试。";
        }
    }
    
    /**
     * 获取会话历史（如果Dify支持）
     */
    public String getConversationHistory(String sessionId) {
        try {
            String url = difyApiUrl + "/conversations/" + sessionId;
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + apiKey);
            
            HttpEntity<Void> request = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.GET, request, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                return response.getBody();
            }
            
        } catch (Exception e) {
            log.error("获取会话历史失败: {}", e.getMessage());
        }
        
        return null;
    }
}
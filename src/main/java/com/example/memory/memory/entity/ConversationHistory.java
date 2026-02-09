//package com.example.memory.memory.entity;
//
//import org.springframework.data.annotation.Id;
//import org.springframework.data.elasticsearch.annotations.Document;
//import org.springframework.data.elasticsearch.annotations.Field;
//import org.springframework.data.elasticsearch.annotations.FieldType;
//import java.time.LocalDateTime;
//import java.util.Map;
//
//@Document(indexName = "conversation_history")
//public class ConversationHistory {
//    @Id
//    private String id;
//    @Field(type = FieldType.Keyword)
//    private String sessionId;
//    @Field(type = FieldType.Text)
//    private String userQuery;
//    @Field(type = FieldType.Text)
//    private String aiResponse;
//    @Field(type = FieldType.DenseVector, dims = 1536)
//    private float[] embedding;
//    @Field(type = FieldType.Date)
//    private LocalDateTime timestamp;
//    @Field(type = FieldType.Object)
//    private Map<String, Object> metadata;
//
//    // Getters and Setters
//    // Constructor
//}